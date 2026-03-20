package com.tourism.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("scenic_spot")
public class ScenicSpot {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String level;     // 5A, 4A
    private String province;
    private String city;
    private String district;
    private String address;
    private String intro;     // 简介
    private String ticketGuide; // 购票指引
    private String openTime;
    private String playTime;
    private String coverImg;
    private Integer heatValue; // 热度
    private Integer status;    // 1上架
    private String category;   // 分类
}