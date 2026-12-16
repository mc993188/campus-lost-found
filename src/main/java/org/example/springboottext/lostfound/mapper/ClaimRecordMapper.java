package org.example.springboottext.lostfound.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.springboottext.lostfound.entity.ClaimQuery;
import org.example.springboottext.lostfound.entity.ClaimRecord;

import java.util.List;

//认领记录表的mapper
public interface ClaimRecordMapper {
    List<ClaimRecord> selectByQuery(ClaimQuery query);

    // 统计专用：只让数据库返回数量，不再把整表拉回内存再 size()
    long countAll();

    ClaimRecord selectById(@Param("id") Long id);

    int insert(ClaimRecord record);

    int updateAudit(ClaimRecord record);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    //通过一条申请后，把同一物品其他待审核的都拒绝掉
    int updateStatusByItemExcept(@Param("itemType") Integer itemType,
                                 @Param("itemId") Long itemId,
                                 @Param("excludeId") Long excludeId);

    int deleteById(@Param("id") Long id);

    //查这个用户是不是已经申请过这个物品
    int countPending(@Param("itemType") Integer itemType,
                     @Param("itemId") Long itemId,
                     @Param("claimantId") Long claimantId);

    //查这个物品已经通过了几条认领申请
    int countApproved(@Param("itemType") Integer itemType, @Param("itemId") Long itemId);
}
