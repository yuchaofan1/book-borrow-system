package com.book.controller;

import com.book.common.Result;
import com.book.entity.User;
import com.book.service.UserService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestBody User user){
        User loginUser = userService.login(user.getUsername(), user.getPassword());
        if (loginUser == null) return Result.fail(400, "账号或密码错误");
        return Result.ok(loginUser);
    }


//    @PostMapping("/register")
//    public String register(@RequestBody User user){
//        boolean ok = userService.register(user);
//        return ok ? "注册成功" : "注册失败";
//    }
@PostMapping("/register")
public Result<Void> register(@RequestBody User user){
    boolean ok = userService.register(user);
    return ok ? Result.ok("注册成功", null) : Result.fail(400, "用户名已存在");
}

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Integer id){
        User user = userService.getUserById(id);
        if (user == null) return Result.fail(400, "用户不存在");
        return Result.ok(user);
    }

    @PutMapping
    public Result<Void> update(@RequestBody User user){
        boolean ok = userService.updateUser(user);
        return ok ? Result.ok("修改成功", null) : Result.fail(400, "修改失败");
    }
}
