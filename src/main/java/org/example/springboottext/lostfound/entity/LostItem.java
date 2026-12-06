package org.example.springboottext.lostfound.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// 失物信息，对应 lost_item 表
@Data
public class LostItem {

    @ExcelProperty("失物ID")
    private Long id;

    @ExcelProperty("物品名称")
    private String title;

    @ExcelProperty("分类")
    private String category;

    @ExcelProperty("丢失地点")
    private String lostPlace;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @ExcelProperty("丢失时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm") // 让Excel里的时间好看一点
    private LocalDateTime lostTime;

    @ExcelProperty("物品描述")
    private String description;

    @ExcelProperty("联系方式")
    private String contact;

    @ExcelProperty("状态")
    private Integer status; // 0 待认领，1 已认领，2 已关闭

    @ExcelProperty("发布人ID")
    private Long publisherId;

    @ExcelProperty("发布人昵称")
    private String publisherName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @ExcelProperty("发布时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updateTime;

    private Integer deleted;

    @ExcelProperty("物品图片路径")
    private String imageUrl;

    public String getLostTimeText() {
        return lostTime == null ? "" : lostTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}