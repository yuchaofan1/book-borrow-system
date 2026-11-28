package com.book.controller;

import com.book.common.AuthInterceptor;
import com.book.common.PageResult;
import com.book.common.Result;
import com.book.entity.Borrow;
import com.book.service.BorrowService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/borrow")
public class BorrowController {
    @Resource
    private BorrowService borrowService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Borrow borrow,
                            @RequestAttribute(AuthInterceptor.ATTR_USER_ID) Integer currentUserId) {
        borrow.setUserId(currentUserId);
        boolean ok = borrowService.borrowBook(borrow);
        return ok ? Result.ok("借书成功", null) : Result.fail(400, "借书失败");
    }

    @PutMapping("/return/{id}")
    public Result<Void> returnBook(@PathVariable Integer id,
                                   @RequestAttribute(AuthInterceptor.ATTR_USER_ID) Integer currentUserId,
                                   @RequestAttribute(AuthInterceptor.ATTR_USER_ROLE) String currentRole) {
        boolean ok = borrowService.returnBook(id, currentUserId, currentRole);
        return ok ? Result.ok("还书成功", null) : Result.fail(400, "还书失败");
    }

    @GetMapping("/user/{userId}")
    public Result<List<Borrow>> getList(@PathVariable Integer userId,
                                        @RequestAttribute(AuthInterceptor.ATTR_USER_ID) Integer currentUserId,
                                        @RequestAttribute(AuthInterceptor.ATTR_USER_ROLE) String currentRole) {
        if (!"admin".equals(currentRole) && !userId.equals(currentUserId)) {
            return Result.fail(403, "无权查看他人借阅记录");
        }
        return Result.ok(borrowService.getBorrowListByUserId(userId));
    }

    /**
     * 管理员借阅列表：按用户、图书、状态筛选，分页返回。
     * status 取值 borrowing / overdue / returned，不传则全部。
     */
    @GetMapping("/admin/list")
    public Result<PageResult<Borrow>> adminList(@RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size,
                                                @RequestParam(required = false) Integer userId,
                                                @RequestParam(required = false) Integer bookId,
                                                @RequestParam(required = false) String status) {
        return Result.ok(borrowService.pageAll(page, size, userId, bookId, status));
    }
}
