package com.lifemate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lifemate.entity.BlogLike;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BlogLikeMapper extends BaseMapper<BlogLike> {

    @Insert("INSERT IGNORE INTO tb_blog_like (blog_id, user_id, create_time) VALUES (#{blogId}, #{userId}, NOW())")
    int insertIgnore(@Param("blogId") Long blogId, @Param("userId") Long userId);

    @Delete("DELETE FROM tb_blog_like WHERE blog_id = #{blogId} AND user_id = #{userId}")
    int delete(@Param("blogId") Long blogId, @Param("userId") Long userId);
}
