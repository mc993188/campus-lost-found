package org.example.springboottext.lostfound.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.springboottext.lostfound.entity.FoundItem;
import org.example.springboottext.lostfound.entity.ItemFilter;
import org.example.springboottext.lostfound.entity.ItemQuery;

import java.util.List;

// 招领表的 mapper
public interface FoundItemMapper {
    List<FoundItem> selectByQuery(ItemQuery query);

    // 导出专用：筛选条件与 selectByQuery 完全一致，但参数对象不带分页字段，PageHelper 不会介入
    List<FoundItem> selectAllForExport(ItemFilter filter);

    // 统计专用：只让数据库返回数量，不再把整表拉回内存再 size()
    long countAll();

    FoundItem selectById(@Param("id") Long id);

    int insert(FoundItem item);

    int update(FoundItem item);

    int logicalDelete(@Param("id") Long id);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    List<String> selectCategories();

    // <foreach> 批量查询：按主键集合一次取回，避免 N+1 次单条查询
    List<FoundItem> selectByIds(@Param("ids") List<Long> ids);

    // <foreach> 批量插入：适用于初始化/数据迁移场景
    int batchInsert(@Param("list") List<FoundItem> items);
}
