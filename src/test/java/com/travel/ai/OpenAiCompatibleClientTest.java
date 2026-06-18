package com.travel.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class OpenAiCompatibleClientTest {
    private HttpServer server;

    @AfterEach void stopServer() {
        if (server != null) server.stop(0);
    }

    @Test void sendsOpenAiCompatibleRequestAndReadsAnswer() throws Exception {
        AtomicReference<String> authorization = new AtomicReference<>();
        AtomicReference<String> body = new AtomicReference<>();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] response = "{\"choices\":[{\"message\":{\"content\":\"北京路线建议\"}}]}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();

        String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/v1/chat/completions";
        AiProviderConfig config = new AiProviderConfig("agnes", "Agnes AI", url,
                "agnes-2.0-flash", "test-key");
        OpenAiCompatibleClient client = new OpenAiCompatibleClient(new ObjectMapper(), 2000, 2000);

        assertEquals("北京路线建议", client.chat(config, "系统提示", "用户问题"));
        assertEquals("Bearer test-key", authorization.get());
        assertTrue(body.get().contains("\"model\":\"agnes-2.0-flash\""));
        assertTrue(body.get().contains("\"stream\":false"));
    }

    @Test void rejectsUnauthorizedResponse() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            byte[] response = "{\"error\":\"unauthorized\"}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(401, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/v1/chat/completions";
        OpenAiCompatibleClient client = new OpenAiCompatibleClient(new ObjectMapper(), 2000, 2000);
        AiClientException error = assertThrows(AiClientException.class,
                () -> client.chat(new AiProviderConfig("agnes", "Agnes AI", url, "model", "bad"), "s", "u"));
        assertEquals(401, error.getStatusCode());
    }
}
