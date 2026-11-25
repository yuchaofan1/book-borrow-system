package com.book.service;

import com.book.entity.User;

public interface UserService {
    User login(String username, String password);
    boolean register(User user);
    User getUserById(Integer id);
    boolean updateUser(User user);
}
