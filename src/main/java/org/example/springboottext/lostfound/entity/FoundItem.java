package org.example.springboottext.lostfound.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// 招领信息，对应 found_item 表
@Data
public class FoundItem {
    private Long id;
    private String title;
    private String category;
    private String foundPlace;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime foundTime;
    private String description;
    // 联系方式，页面上要打码
    private String contact;
    // 0 待认领，1 已归还，2 已关闭
    private Integer status;
    private Long publisherId;
    private String publisherName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updateTime;
    // 0 正常，1 已删除
    private Integer deleted;

    // 👇 新增：用来存储图片路径
    private String imageUrl;

    public String getFoundTimeText() {
        return foundTime == null ? "" : foundTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}