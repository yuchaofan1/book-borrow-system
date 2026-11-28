package com.book.controller;

import com.book.common.Result;
import com.book.entity.Book;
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
    public Result<Void> add(@RequestBody Borrow borrow){
        boolean ok = borrowService.borrowBook(borrow);
        return ok ? Result.ok("借书成功", null) : Result.fail(400, "借书失败");
    }


    @PutMapping("/return/{id}")
    public Result<Void> returnBook(@PathVariable Integer id){
        boolean ok = borrowService.returnBook(id);
        return ok ? Result.ok("还书成功", null) : Result.fail(400, "还书失败");
    }

    @GetMapping("/user/{userId}")
    public Result<List<Borrow>> getList(@PathVariable Integer userId){
        return Result.ok(borrowService.getBorrowListByUserId(userId));
    }

}
