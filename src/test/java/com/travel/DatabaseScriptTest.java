package com.travel;

import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseScriptTest {
    @Test void scriptRespectsMysql50Utf8Constraints() throws Exception {
        String sql=new String(getClass().getResourceAsStream("/travel_ai.sql").readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(sql.contains("CHARACTER SET utf8"));
        assertFalse(sql.toLowerCase().contains("utf8mb4"));
        assertFalse(sql.toUpperCase().contains(" GENERATED ALWAYS "));
        assertEquals(17,sql.split("CREATE TABLE", -1).length-1);
    }
}
