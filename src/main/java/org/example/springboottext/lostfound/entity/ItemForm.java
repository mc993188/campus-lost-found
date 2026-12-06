package org.example.springboottext.lostfound.entity;

import lombok.Data;

// 新增和修改用的表单
@Data
public class ItemForm {
    private String title;
    private String category;
    private String place;
    private String time;
    private String description;
    private String contact;
    private Integer status;

    // 接收并传递图片路径
    private String imageUrl;
}