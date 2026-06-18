package com.travel.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InputUtilTest {
    @Test void acceptsChineseUtf8(){assertEquals("杭州西湖",InputUtil.clean(" 杭州西湖 ",20));}
    @Test void rejectsEmoji(){assertThrows(IllegalArgumentException.class,()->InputUtil.clean("西湖😀",20));}
    @Test void rejectsOversizedInput(){assertThrows(IllegalArgumentException.class,()->InputUtil.clean("12345",4));}
    @Test void parsesPositiveInteger(){assertEquals(2,InputUtil.positiveInt("2",1));assertEquals(1,InputUtil.positiveInt("-1",1));}
}
