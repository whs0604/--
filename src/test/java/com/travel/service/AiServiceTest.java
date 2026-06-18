package com.travel.service;

import com.travel.ai.*;
import com.travel.dao.AiChatDao;
import com.travel.dao.ContentDao;
import com.travel.entity.AiChat;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AiServiceTest {
    @Test void recordsProviderAndRemovesEmojiFromAnswer() throws Exception {
        AiChatDao dao = mock(AiChatDao.class);
        ContentDao contentDao = mock(ContentDao.class);
        OpenAiCompatibleClient client = mock(OpenAiCompatibleClient.class);
        AiProviderRegistry registry = new AiProviderRegistry(
                "agnes", "https://example.com/v1/chat/completions", "agnes-2.0-flash", "key",
                "https://api.deepseek.com/chat/completions", "deepseek-chat", "");
        when(client.chat(any(), anyString(), anyString())).thenReturn("路线很好😀\n请提前预约");
        AiService service = new AiService(dao, registry, client, contentDao, 12000, false);

        AiChat result = service.ask(2, "北京三日游", "route");
        assertEquals("success", result.getCallStatus());
        assertEquals("agnes", result.getProviderName());
        assertFalse(result.getAnswer().contains("😀"));
        ArgumentCaptor<AiChat> captor = ArgumentCaptor.forClass(AiChat.class);
        verify(dao).insert(captor.capture());
        assertEquals("agnes", captor.getValue().getProviderName());
    }

    @Test void fallsBackWhenProviderIsUnavailable() throws Exception {
        AiChatDao dao = mock(AiChatDao.class);
        ContentDao contentDao = mock(ContentDao.class);
        OpenAiCompatibleClient client = mock(OpenAiCompatibleClient.class);
        AiProviderRegistry registry = new AiProviderRegistry(
                "deepseek", "https://example.com", "agnes", "",
                "https://example.com", "deepseek-chat", "key");
        when(client.chat(any(), anyString(), anyString())).thenThrow(new AiClientException("timeout"));
        AiService service = new AiService(dao, registry, client, contentDao, 12000, true);

        AiChat result = service.ask(2, "预算3000元", "budget");
        assertEquals("fallback", result.getCallStatus());
        assertEquals("deepseek", result.getProviderName());
        assertTrue(result.getAnswer().contains("演示模式"));
    }

    @Test void strictModeRecordsFailureAndDoesNotReturnDemoAnswer() throws Exception {
        AiChatDao dao = mock(AiChatDao.class);
        ContentDao contentDao = mock(ContentDao.class);
        OpenAiCompatibleClient client = mock(OpenAiCompatibleClient.class);
        AiProviderRegistry registry = new AiProviderRegistry(
                "agnes", "https://example.com", "agnes-2.0-flash", "key",
                "https://example.com", "deepseek-chat", "");
        when(client.chat(any(), anyString(), anyString())).thenThrow(new AiClientException("unauthorized", 401));
        AiService service = new AiService(dao, registry, client, contentDao, 12000, false);

        assertThrows(IllegalStateException.class, () -> service.ask(2, "北京三日游", "route"));
        ArgumentCaptor<AiChat> captor = ArgumentCaptor.forClass(AiChat.class);
        verify(dao).insert(captor.capture());
        assertEquals("failed", captor.getValue().getCallStatus());
        assertFalse(captor.getValue().getAnswer().contains("演示模式"));
    }
}
