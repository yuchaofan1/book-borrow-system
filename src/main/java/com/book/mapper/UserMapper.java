package com.book.mapper;

import com.book.entity.User;
import org.apache.ibatis.annotations.Mapper;

public interface UserMapper {
    User selectByUsername(String username);
    int insertUser(User user);
    User selectById(Integer id);
    int updateUser(User user);
}
