package com.book.controller;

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
    public Object login(@RequestBody User user){
        User loginUser = userService.login(user.getUsername(), user.getPassword());
        if(loginUser != null){
            return loginUser;
        }
        return "账号或密码错误";
    }

//    @PostMapping("/register")
//    public String register(@RequestBody User user){
//        boolean ok = userService.register(user);
//        return ok ? "注册成功" : "注册失败";
//    }
@PostMapping("/register")
public String register(@RequestBody User user){
    try {
        boolean ok = userService.register(user);
        if(ok){
            return "注册成功";
        }else{
            return "用户名已存在";
        }
    } catch (Exception e) {
        return "注册异常：" + e.getMessage();
    }
}




    @GetMapping("/{id}")
    public User getById(@PathVariable Integer id){
        return userService.getUserById(id);
    }

    @PutMapping
    public String update(@RequestBody User user){
        boolean ok = userService.updateUser(user);
        return ok ? "修改成功" : "修改失败";
    }
}
