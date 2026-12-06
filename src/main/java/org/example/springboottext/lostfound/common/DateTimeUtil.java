package org.example.springboottext.lostfound.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

// 把表单里的日期字符串转成时间，两种格式都能处理
public final class DateTimeUtil {
    private static final DateTimeFormatter MINUTE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter HTML = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private DateTimeUtil() {
    }

    public static LocalDateTime parse(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new BizException("请选择时间");
        }
        String text = value.trim().replace('T', ' ');
        try {
            if (text.length() == 16) {
                return LocalDateTime.parse(text, MINUTE);
            }
            return LocalDateTime.parse(text);
        } catch (DateTimeParseException e) {
            throw new BizException("时间格式不正确，应为 yyyy-MM-dd HH:mm");
        }
    }

    public static String formatForInput(LocalDateTime value) {
        if (value == null) {
            return "";
        }
        return value.format(HTML);
    }
}
