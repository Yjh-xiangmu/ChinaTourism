package com.tourism.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("travel_log")
public class TravelLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long spotId; // 允许为 null
    private String title;
    private String content;
    private String images;
    private LocalDateTime publishTime;
    private Integer status;

    // --- 以下是扩展字段 (数据库表中不存在) ---

    @TableField(exist = false)
    private String userNickname;

    @TableField(exist = false)
    private String userAvatar;

    // 新增：用于给前端展示关联的景点名
    @TableField(exist = false)
    private String spotName;
}