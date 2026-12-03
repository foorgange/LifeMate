package com.lifemate.mapper;

import com.lifemate.entity.Follow;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

/** tb_follow 表数据访问接口（MyBatis-Plus 提供基础 CRUD）。 */
public interface FollowMapper extends BaseMapper<Follow> {

    @Insert("INSERT IGNORE INTO tb_follow (user_id, follow_user_id, create_time) VALUES (#{userId}, #{followUserId}, NOW())")
    int insertIgnore(@Param("userId") Long userId, @Param("followUserId") Long followUserId);

    @Delete("DELETE FROM tb_follow WHERE user_id = #{userId} AND follow_user_id = #{followUserId}")
    int deleteByUserAndFollow(@Param("userId") Long userId, @Param("followUserId") Long followUserId);

}
