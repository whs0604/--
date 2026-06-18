package com.travel.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {
    @Test void hashesAndVerifiesPassword() {
        String hash=PasswordUtil.hash("StrongPass123");
        assertTrue(hash.startsWith("pbkdf2$"));
        assertTrue(PasswordUtil.verify("StrongPass123",hash));
        assertFalse(PasswordUtil.verify("wrong",hash));
    }
    @Test void malformedHashIsRejected(){assertFalse(PasswordUtil.verify("x","not-a-hash"));}
    @Test void verifiesSeededAdminPassword(){
        assertTrue(PasswordUtil.verify("Admin@123","pbkdf2$65536$YWRtaW4tc2FsdC0xMjM0NQ==$pxBbG0zq4FiSOrcsk1rkyco5P1EauyaFbgHnxbAlZgc="));
    }
}
