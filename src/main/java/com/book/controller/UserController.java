package com.book.controller;

import com.book.common.AuthInterceptor;
import com.book.common.JwtUtil;
import com.book.common.LoginResult;
import com.book.common.PageResult;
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
    @Resource
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<LoginResult> login(@RequestBody User user) {
        User loginUser = userService.login(user.getUsername(), user.getPassword());
        if (loginUser == null) return Result.fail(400, "账号或密码错误");
        return Result.ok(new LoginResult(jwtUtil.createToken(loginUser), loginUser));
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        boolean ok = userService.register(user);
        return ok ? Result.ok("注册成功", null) : Result.fail(400, "注册失败");
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Integer id,
                                @RequestAttribute(AuthInterceptor.ATTR_USER_ID) Integer currentUserId,
                                @RequestAttribute(AuthInterceptor.ATTR_USER_ROLE) String currentRole) {
        if (!"admin".equals(currentRole) && !id.equals(currentUserId)) {
            return Result.fail(403, "无权查看该用户");
        }
        User user = userService.getUserById(id);
        if (user == null) return Result.fail(400, "用户不存在");
        return Result.ok(user);
    }

    @PutMapping
    public Result<Void> update(@RequestBody User user,
                               @RequestAttribute(AuthInterceptor.ATTR_USER_ID) Integer currentUserId) {
        if (user.getId() == null || !user.getId().equals(currentUserId)) {
            return Result.fail(403, "只能修改自己的资料");
        }
        boolean ok = userService.updateUser(user);
        return ok ? Result.ok("修改成功", null) : Result.fail(400, "修改失败");
    }

    /** 管理员：用户列表，支持按用户名或姓名搜索、分页 */
    @GetMapping("/admin/list")
    public Result<PageResult<User>> adminList(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) String keyword) {
        return Result.ok(userService.pageUsers(page, size, keyword));
    }

    /** 管理员：启用或禁用账号 */
    @PutMapping("/admin/{id}/enabled")
    public Result<Void> setEnabled(@PathVariable Integer id, @RequestParam Integer enabled) {
        boolean ok = userService.setEnabled(id, enabled);
        return ok ? Result.ok("状态已更新", null) : Result.fail(400, "状态更新失败");
    }

    /** 管理员：重置密码，不传则重置为 123456 */
    @PutMapping("/admin/{id}/password")
    public Result<Void> resetPassword(@PathVariable Integer id,
                                      @RequestParam(required = false) String password) {
        boolean ok = userService.resetPassword(id, password);
        return ok ? Result.ok("密码已重置", null) : Result.fail(400, "密码重置失败");
    }

    /** 管理员：调整角色，user 或 admin */
    @PutMapping("/admin/{id}/role")
    public Result<Void> setRole(@PathVariable Integer id, @RequestParam String role) {
        boolean ok = userService.setRole(id, role);
        return ok ? Result.ok("角色已更新", null) : Result.fail(400, "角色更新失败");
    }
}
