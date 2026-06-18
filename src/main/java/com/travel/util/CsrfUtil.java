package com.travel.util;

import javax.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.util.Base64;

public final class CsrfUtil {
    public static final String SESSION_KEY = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();
    private CsrfUtil() {}

    public static String ensure(HttpSession session) {
        Object token = session.getAttribute(SESSION_KEY);
        if (token == null) {
            byte[] bytes = new byte[24];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(SESSION_KEY, token);
        }
        return token.toString();
    }

    public static boolean valid(HttpSession session, String token) {
        Object expected = session.getAttribute(SESSION_KEY);
        return expected != null && token != null &&
                java.security.MessageDigest.isEqual(expected.toString().getBytes(), token.getBytes());
    }
}
