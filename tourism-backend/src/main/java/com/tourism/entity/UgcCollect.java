package com.tourism.entity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
@Data @TableName("ugc_collect")
public class UgcCollect { private Long id; private Long postId; private Long userId; }