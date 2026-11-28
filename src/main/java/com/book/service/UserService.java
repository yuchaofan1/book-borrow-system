package com.book.service;

import com.book.common.PageResult;
import com.book.entity.User;

public interface UserService {
    User login(String username, String password);
    boolean register(User user);
    User getUserById(Integer id);
    boolean updateUser(User user);
    PageResult<User> pageUsers(int pageNo, int size, String keyword);
    boolean setEnabled(Integer id, Integer enabled);
    boolean resetPassword(Integer id, String password);
    boolean setRole(Integer id, String role);
}
