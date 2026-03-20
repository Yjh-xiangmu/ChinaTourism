package com.tourism.entity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
@Data @TableName("ugc_like")
public class UgcLike { private Long id; private Long postId; private Long userId; }