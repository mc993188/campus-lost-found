package org.example.springboottext.lostfound.common;

// 给联系方式打码，别把完整手机号邮箱显示出来
public final class MaskUtil {
    private MaskUtil() {
    }

    public static String mask(String contact) {
        if (contact == null || contact.trim().isEmpty()) {
            return "***";
        }
        String value = contact.trim();
        if (value.matches("1\\d{10}")) {
            return value.substring(0, 3) + "****" + value.substring(7);
        }
        int at = value.indexOf('@');
        if (at > 0) {
            String name = value.substring(0, at);
            String keep = name.length() <= 2 ? name.substring(0, 1) : name.substring(0, 2);
            return keep + "***" + value.substring(at);
        }
        if (value.length() <= 2) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < value.length(); i++) {
                sb.append('*');
            }
            return sb.toString();
        }
        return value.substring(0, 2) + "***";
    }
}
