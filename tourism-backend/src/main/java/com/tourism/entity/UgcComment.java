package com.tourism.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ugc_comment")
public class UgcComment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long postId;
    private Long userId;
    private String content;
    private LocalDateTime createTime;

    // 扩展字段：给前端展示评论人的名字头像
    @TableField(exist = false)
    private String nickname;
    @TableField(exist = false)
    private String avatar;
}