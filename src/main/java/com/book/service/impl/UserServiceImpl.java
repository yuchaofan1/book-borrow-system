package com.book.service.impl;

import com.book.common.PageResult;
import com.book.entity.User;
import com.book.mapper.UserMapper;
import com.book.service.UserService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Resource
    private UserMapper userMapper;

    /**
     * 登录校验：直接比对库里的密码（当前方案为明文存储，不做哈希）。
     */
    @Override
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }
        User user = userMapper.selectByUsername(username.trim());
        if (user == null) {
            return null;
        }
        if (user.getEnabled() != null && user.getEnabled() == 0) {
            throw new IllegalArgumentException("账号已被禁用，请联系管理员");
        }
        if (user.getPassword() == null || !user.getPassword().equals(password)) {
            return null;
        }
        return user;
    }

    @Override
    public boolean register(User user) {
        String username = user.getUsername() == null ? "" : user.getUsername().trim();
        String password = user.getPassword() == null ? "" : user.getPassword();
        String name = user.getName() == null ? "" : user.getName().trim();
        if (username.isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (username.length() < 3 || username.length() > 20) {
            throw new IllegalArgumentException("用户名长度需为 3 到 20 个字符");
        }
        if (password.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (password.length() < 6 || password.length() > 20) {
            throw new IllegalArgumentException("密码长度需为 6 到 20 个字符");
        }
        if (name.isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (name.length() > 20) {
            throw new IllegalArgumentException("姓名不能超过 20 个字符");
        }
        user.setUsername(username);
        user.setName(name);
        // 注册入口只允许创建普通用户，不能信任前端传来的 role
        user.setRole("user");
        user.setEnabled(1);
        User existUser = userMapper.selectByUsername(username);
        if (existUser != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        user.setPassword(password);
        return userMapper.insertUser(user) > 0;
    }

    @Override
    public User getUserById(Integer id) {
        return userMapper.selectById(id);
    }

    /**
     * 修改用户。没传密码说明用户没改密码，沿用库里的旧密码；
     * 传了新密码则覆盖。
     */
    @Override
    public boolean updateUser(User user) {
        User old = userMapper.selectById(user.getId());
        if (old == null) {
            return false;
        }
        // 没传的字段沿用旧值，避免把用户名、姓名、角色清空
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            user.setUsername(old.getUsername());
        } else {
            user.setUsername(user.getUsername().trim());
        }
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            user.setName(old.getName());
        } else {
            user.setName(user.getName().trim());
        }
        // 角色只能沿用库里的值，防止前端改 role 提权
        user.setRole(old.getRole());
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword(old.getPassword());
        } else if (user.getPassword().length() < 6 || user.getPassword().length() > 20) {
            throw new IllegalArgumentException("密码长度需为 6 到 20 个字符");
        }
        return userMapper.updateUser(user) > 0;
    }

    @Override
    public PageResult<User> pageUsers(int pageNo, int size, String keyword) {
        int page = Math.max(pageNo, 1);
        int pageSize = Math.min(Math.max(size, 1), 50);
        String kw = keyword == null ? null : keyword.trim();
        long total = userMapper.countByKeyword(kw);
        if (total == 0) {
            return new PageResult<>(0, Collections.emptyList());
        }
        List<User> list = userMapper.selectPage(kw, (page - 1) * pageSize, pageSize);
        return new PageResult<>(total, list);
    }

    @Override
    public boolean setEnabled(Integer id, Integer enabled) {
        if (enabled == null || (enabled != 0 && enabled != 1)) {
            throw new IllegalArgumentException("启用状态只能是 0 或 1");
        }
        return userMapper.updateEnabled(id, enabled) > 0;
    }

    @Override
    public boolean resetPassword(Integer id, String password) {
        if (password == null || password.trim().isEmpty()) {
            password = "123456";
        }
        if (password.length() < 6 || password.length() > 20) {
            throw new IllegalArgumentException("密码长度需为 6 到 20 个字符");
        }
        return userMapper.updatePassword(id, password) > 0;
    }

    @Override
    public boolean setRole(Integer id, String role) {
        if (!"user".equals(role) && !"admin".equals(role)) {
            throw new IllegalArgumentException("角色只能是 user 或 admin");
        }
        return userMapper.updateRole(id, role) > 0;
    }
}
