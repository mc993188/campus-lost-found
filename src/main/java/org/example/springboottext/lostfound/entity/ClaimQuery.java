package org.example.springboottext.lostfound.entity;

import lombok.Data;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

// 认领记录的查询条件
@Data
public class ClaimQuery {
    private Integer status;
    private Integer itemType;
    private String keyword;
    // true 表示只看自己的，管理员可以关掉看全部
    private Boolean onlyMine;
    private Long currentUserId;
    private Integer pageNum = 1;
    private Integer pageSize = 8;

    public void normalize() {
        if (keyword != null) {
            keyword = keyword.trim();
            if (keyword.isEmpty()) {
                keyword = null;
            }
        }
        if (status != null && (status < 0 || status > 2)) {
            throw new IllegalArgumentException("审核状态值只能是 0、1、2");
        }
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1 || pageSize > 50) {
            pageSize = 8;
        }
    }

    public String toQueryString() {
        StringBuilder sb = new StringBuilder();
        append(sb, "status", status);
        append(sb, "itemType", itemType);
        append(sb, "keyword", keyword);
        // 管理员可能勾选“只看自己”，这个筛选条件同样要在翻页时保留
        append(sb, "onlyMine", onlyMine);
        return sb.toString();
    }

    private static void append(StringBuilder sb, String key, Object value) {
        if (value != null && !"".equals(value)) {
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(key).append('=').append(urlEncode(value.toString()));
        }
    }

    private static String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return value;
        }
    }
}
