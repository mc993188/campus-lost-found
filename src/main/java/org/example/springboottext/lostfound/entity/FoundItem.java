package org.example.springboottext.lostfound.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// 招领信息，对应 found_item 表
@Data
public class FoundItem {
    @ExcelProperty("招领ID")
    private Long id;

    @ExcelProperty("物品名称")
    private String title;

    @ExcelProperty("分类")
    private String category;

    @ExcelProperty("拾获地点")
    private String foundPlace;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @ExcelProperty("拾获时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm")
    private LocalDateTime foundTime;

    @ExcelProperty("物品描述")
    private String description;

    // 联系方式，页面上要打码；导出给管理员看的是完整值
    @ExcelProperty("联系方式")
    private String contact;

    // 0 待认领，1 已归还，2 已关闭
    @ExcelProperty("状态")
    private Integer status;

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

    // 0 正常，1 已删除
    private Integer deleted;

    @ExcelProperty("物品图片路径")
    private String imageUrl;

    public String getFoundTimeText() {
        return foundTime == null ? "" : foundTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}