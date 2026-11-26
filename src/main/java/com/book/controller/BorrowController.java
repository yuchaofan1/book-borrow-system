package com.book.controller;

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
    public String borrow(@RequestBody Borrow borrow){
        boolean ok = borrowService.borrowBook(borrow);
        return ok ? "借书成功" : "借书失败";
    }

    @PutMapping("/return/{id}")
    public String returnBook(@PathVariable Integer id){
        boolean ok = borrowService.returnBook(id);
        return ok ? "还书成功" : "还书失败";
    }

    @GetMapping("/user/{userId}")
    public List<Borrow> getList(@PathVariable Integer userId){
        return borrowService.getBorrowListByUserId(userId);
    }
}
