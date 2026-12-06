package org.example.springboottext.lostfound.entity;

import lombok.Data;

// 认领申请表单
@Data
public class ClaimForm {
    private Integer itemType;
    private Long itemId;
    private String claimDesc;
    private String contact;
}
