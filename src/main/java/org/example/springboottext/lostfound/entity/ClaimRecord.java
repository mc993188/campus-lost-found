package org.example.springboottext.lostfound.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// 认领记录，对应 claim_record 表
@Data
public class ClaimRecord {
    private Long id;
    // 1 是失物，2 是招领
    private Integer itemType;
    private Long itemId;
    private String itemTitle;
    // 发布人 id，审核的时候要判断是不是本人
    private Long publisherId;
    private Long claimantId;
    private String claimantName;
    private String claimDesc;
    // 联系方式，显示的时候要打码
    private String contact;
    // 0 待审核，1 已通过，2 已拒绝
    private Integer status;
    private Long auditUserId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime auditTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;

    public String getCreateTimeText() {
        return createTime == null ? "" : createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}
