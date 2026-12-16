package org.example.springboottext.lostfound.entity;

import lombok.Data;

/**
 * 导出专用的筛选条件。
 *
 * <p>故意不包含 pageNum / pageSize 这两个字段。
 * 原因：配置里开了 {@code pagehelper.support-methods-arguments=true}，
 * 此时 PageHelper 会自动从 Mapper 方法的参数对象里读取 pageNum / pageSize 并追加 LIMIT。
 * 如果导出直接把 {@link ItemQuery} 传进去，就算不调用 startPage 也会被悄悄截断成一页。
 * 导出要的是全量，所以单独用一个不带分页字段的参数对象。
 */
@Data
public class ItemFilter {
    private String keyword;
    private String category;
    private Integer status;
    private String startDate;
    private String endDate;

    /** 从列表查询条件里剥出筛选部分，分页参数不参与导出 */
    public static ItemFilter from(ItemQuery query) {
        ItemFilter filter = new ItemFilter();
        filter.setKeyword(query.getKeyword());
        filter.setCategory(query.getCategory());
        filter.setStatus(query.getStatus());
        filter.setStartDate(query.getStartDate());
        filter.setEndDate(query.getEndDate());
        return filter;
    }
}
