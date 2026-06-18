package com.travel.util;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import static org.junit.jupiter.api.Assertions.*;

class CsrfUtilTest {
    @Test void tokenIsStableAndValidated(){
        MockHttpSession session=new MockHttpSession();
        String token=CsrfUtil.ensure(session);
        assertEquals(token,CsrfUtil.ensure(session));
        assertTrue(CsrfUtil.valid(session,token));
        assertFalse(CsrfUtil.valid(session,"bad"));
    }
}
