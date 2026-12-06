package org.example.springboottext.lostfound.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * 注解式 Mapper 示例（与 XML Mapper 对照）。
 *
 * MyBatis 提供两种写法：
 * 1) XML：适合复杂动态 SQL（{@code <where>}/{@code <set>}/{@code <foreach>} 等），SQL 与 Java 解耦；
 * 2) 注解：适合简单、固定的 SQL，直接写在接口方法上，改动一目了然。
 *
 * 这里只放固定 SQL 的统计查询；业务多条件查询仍由 XML Mapper 承担，
 * 同一个方法不要同时在注解和 XML 里定义，否则会重复加载。
 */
@Repository
public interface StatsMapper {

    @Select("SELECT COUNT(*) FROM lost_item WHERE deleted = 0 AND status = 0")
    int countPendingLost();

    @Select("SELECT COUNT(*) FROM found_item WHERE deleted = 0 AND status = 0")
    int countPendingFound();

    @Select("SELECT COUNT(*) FROM claim_record WHERE status = 0")
    int countPendingClaims();

    @Select("SELECT category, COUNT(*) AS cnt FROM lost_item WHERE deleted = 0 GROUP BY category ORDER BY cnt DESC")
    List<Map<String, Object>> lostCategoryStats();

    // 多参数时用 @Param 绑定，SQL 中写 #{userId}，和 XML 的 #{...} 语义一致
    @Select("SELECT nickname FROM sys_user WHERE id = #{userId}")
    String findNicknameById(@Param("userId") Long userId);
}
