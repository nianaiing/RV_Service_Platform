package com.auggie.rv_platform.mapper;

import com.auggie.rv_platform.entity.User;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
@Repository
public interface UserMapper {

    @Select("SELECT * FROM rv_service_platform.users WHERE username = #{username} AND role = #{role}")
    User findByUsernameAndRole(@Param("username") String username, @Param("role") String role);

    @Select("SELECT * FROM rv_service_platform.users WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    // 返回值改为 int，表示影响的行数
    int insertUser(@Param("user") User user);

    @Select("SELECT COUNT(*) FROM users WHERE role = #{role}")
    Integer countByRole(@Param("role") String role);

    @Select("SELECT real_name, phone FROM users WHERE user_id = #{userId}")
    @ResultType(Map.class)
    Map<String, Object> findBasicInfoById(@Param("userId") Integer userId);

    @Select("SELECT * FROM users WHERE role = #{role} ORDER BY created_at DESC")
    List<User> findByRole(@Param("role") String role);

    @Delete("DELETE FROM users WHERE user_id = #{userId}")
    int deleteById(@Param("userId") Integer userId);
}