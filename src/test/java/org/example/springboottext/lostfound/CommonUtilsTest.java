package org.example.springboottext.lostfound;

import org.example.springboottext.lostfound.common.BizException;
import org.example.springboottext.lostfound.common.DateTimeUtil;
import org.example.springboottext.lostfound.common.MaskUtil;
import org.example.springboottext.lostfound.entity.ItemQuery;
import org.junit.jupiter.api.Test;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 公共工具类单元测试：覆盖正常、边界与异常三类用例。 */
class CommonUtilsTest {

    @Test
    void maskPhoneEmailAndShortText() {
        assertEquals("138****1111", MaskUtil.mask("13800001111"));
        assertEquals("ab***@campus.edu", MaskUtil.mask("abcde@campus.edu"));
        assertEquals("**", MaskUtil.mask("ab"));
        assertEquals("***", MaskUtil.mask(null));
    }

    @Test
    void parseDateTimeNormalAndBoundary() {
        assertEquals(LocalDateTime.of(2026, 11, 20, 14, 30),
                DateTimeUtil.parse("2026-11-20 14:30"));
        assertEquals(LocalDateTime.of(2026, 11, 20, 14, 30),
                DateTimeUtil.parse("2026-11-20T14:30"));
        assertEquals("2026-11-20T14:30",
                DateTimeUtil.formatForInput(LocalDateTime.of(2026, 11, 20, 14, 30)));
        assertThrows(BizException.class, () -> DateTimeUtil.parse("not-a-date"));
        assertThrows(BizException.class, () -> DateTimeUtil.parse(""));
    }

    @Test
    void normalizeQueryAndBuildPaginationParams() throws UnsupportedEncodingException {
        ItemQuery query = new ItemQuery();
        query.setKeyword("  ");
        query.setCategory("");
        query.setPageNum(0);
        query.setPageSize(999);
        query.normalize();
        assertNull(query.getKeyword());
        assertNull(query.getCategory());
        assertEquals(1, query.getPageNum());
        assertEquals(8, query.getPageSize());

        query.setKeyword("保温杯");
        query.setCategory("生活用品");
        query.setStatus(0);
        // toQueryString 会做 URL 编码，中文关键字在链接里必须是百分号编码后的形式，
        // 否则翻页链接会把条件截断，所以这里断言编码后的值
        assertTrue(query.toQueryString().contains("keyword=" + URLEncoder.encode("保温杯", "UTF-8")));
        assertTrue(query.toQueryString().contains("category=" + URLEncoder.encode("生活用品", "UTF-8")));
        assertTrue(query.toQueryString().contains("status=0"));
        // 编码后不能出现裸中文，否则说明编码被绕过
        assertFalse(query.toQueryString().contains("保温杯"));
    }

    @Test
    void rejectInvalidStatus() {
        ItemQuery query = new ItemQuery();
        query.setStatus(9);
        assertThrows(IllegalArgumentException.class, query::normalize);
    }
}
