package com.book.service.impl;

import com.book.entity.User;
import com.book.mapper.UserMapper;
import com.book.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

@Service
public class UserServiceImpl implements UserService {
    @Resource
    private UserMapper userMapper;
    @Resource
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 登录校验。BCrypt 每次加密结果都不同（内含随机盐），
     * 不能用 equals 比较密文，只能由 matches 用密文里的盐重新计算后比对。
     */
    @Override
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            return null;
        }
        if (user.getPassword() == null || !passwordEncoder.matches(password, user.getPassword())) {
            return null;
        }
        return user;
    }

    @Override
    public boolean register(User user) {
        // 先根据用户名查询
        User existUser = userMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            // 用户名已存在，直接返回 false
            return false;
        }
        // 查重之后再加密，避免无谓的哈希计算
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userMapper.insertUser(user) > 0;
    }

    @Override
    public User getUserById(Integer id) {
        return userMapper.selectById(id);
    }

    /**
     * 修改用户。密码列要单独处理：
     * 没传密码说明用户没改密码，沿用库里的旧密文（直接覆盖会把密码写成 null）；
     * 传了明文才重新加密。
     */
    @Override
    public boolean updateUser(User user) {
        User old = userMapper.selectById(user.getId());
        if (old == null) {
            return false;
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword(old.getPassword());
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userMapper.updateUser(user) > 0;
    }
}
