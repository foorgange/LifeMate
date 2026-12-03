package com.lifemate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 博客点赞关系；数据库唯一约束保证并发下不会重复点赞。 */
@Data
@TableName("tb_blog_like")
public class BlogLike {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long blogId;

    private Long userId;

    private LocalDateTime createTime;
}
