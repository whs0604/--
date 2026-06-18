package com.travel.util;

public final class InputUtil {
    private InputUtil() {}

    public static String clean(String value, int max) {
        if (value == null) return "";
        String v = value.trim();
        if (containsEmoji(v)) throw new IllegalArgumentException("当前数据库不支持 Emoji");
        if (v.length() > max) throw new IllegalArgumentException("输入内容过长");
        return v;
    }

    public static boolean containsEmoji(String value) {
        if (value == null) return false;
        for (int i = 0; i < value.length(); i++) {
            if (Character.isSurrogate(value.charAt(i))) return true;
        }
        return false;
    }

    public static int positiveInt(String value, int fallback) {
        try {
            int n = Integer.parseInt(value);
            return n > 0 ? n : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }
}
