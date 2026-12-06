package org.example.springboottext.lostfound.entity;

import lombok.Data;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

// 失物和招领的查询条件，几个条件可以随便组合
@Data
public class ItemQuery {
    private String keyword;
    private String category;
    private Integer status;
    private String startDate;
    private String endDate;
    private Integer pageNum = 1;
    private Integer pageSize = 8;

    public void normalize() {
        if (keyword != null) {
            keyword = keyword.trim();
            if (keyword.isEmpty()) {
                keyword = null;
            }
        }
        if (category != null) {
            category = category.trim();
            if (category.isEmpty()) {
                category = null;
            }
        }
        if (startDate != null && startDate.trim().isEmpty()) {
            startDate = null;
        }
        if (endDate != null && endDate.trim().isEmpty()) {
            endDate = null;
        }
        if (status != null && (status < 0 || status > 2)) {
            throw new IllegalArgumentException("状态值只能是 0、1、2");
        }
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1 || pageSize > 50) {
            pageSize = 8;
        }
    }

    // 拼分页链接用的参数，翻页时条件不能丢
    public String toQueryString() {
        StringBuilder sb = new StringBuilder();
        append(sb, "keyword", keyword);
        append(sb, "category", category);
        append(sb, "status", status);
        append(sb, "startDate", startDate);
        append(sb, "endDate", endDate);
        return sb.toString();
    }

    private static void append(StringBuilder sb, String key, Object value) {
        if (value != null && !"".equals(value)) {
            if (sb.length() > 0) {
                sb.append('&');
            }
            // 中文关键字、空格、& 等特殊字符必须编码，否则翻页链接会把条件截断
            sb.append(key).append('=').append(urlEncode(value.toString()));
        }
    }

    private static String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return value; // UTF-8 一定存在，理论上不会走到这里
        }
    }
}
