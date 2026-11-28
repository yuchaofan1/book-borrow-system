package com.book.mapper;

import com.book.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {
    User selectByUsername(String username);
    int insertUser(User user);
    User selectById(Integer id);
    int updateUser(User user);
    List<User> selectPage(@Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("size") int size);
    long countByKeyword(@Param("keyword") String keyword);
    int updateEnabled(@Param("id") Integer id, @Param("enabled") Integer enabled);
    int updatePassword(@Param("id") Integer id, @Param("password") String password);
    int updateRole(@Param("id") Integer id, @Param("role") String role);
}
