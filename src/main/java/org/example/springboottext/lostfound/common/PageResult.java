package org.example.springboottext.lostfound.common;

import com.github.pagehelper.PageInfo;
import lombok.Data;

import java.util.Collections;
import java.util.List;

// 分页结果，给前端用
@Data
public class PageResult<T> {
    private List<T> list;
    private long total;
    private int pageNum;
    private int pageSize;
    private int pages;

    public static <T> PageResult<T> of(List<T> list, int pageNum, int pageSize) {
        List<T> safeList = list == null ? Collections.emptyList() : list;
        PageInfo<T> info = new PageInfo<>(safeList);
        PageResult<T> result = new PageResult<>();
        result.setList(safeList);
        result.setTotal(info.getTotal());
        result.setPages(info.getPages());
        // PageHelper 会把越界的页码自动修正
        result.setPageNum(info.getPageNum());
        result.setPageSize(info.getPageSize());
        return result;
    }
}
