package com.book.controller;

import com.book.common.PageResult;
import com.book.common.Result;
import com.book.entity.Book;
import com.book.service.BookService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/book")
public class BookController {
    @Resource
    private BookService bookService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Book book) {
        boolean ok = bookService.addBook(book);
        return ok ? Result.ok("新增图书成功", null) : Result.fail(400, "新增失败");
    }

    @GetMapping("/{id}")
    public Result<Book> getById(@PathVariable Integer id) {
        Book book = bookService.getBookById(id);
        if (book == null) return Result.fail(400, "图书不存在");
        return Result.ok(book);
    }

    @GetMapping("/list")
    public Result<List<Book>> list() {
        return Result.ok(bookService.listBook());
    }

    @GetMapping("/page")
    public Result<PageResult<Book>> page(@RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "10") int size,
                                         @RequestParam(required = false) String keyword) {
        return Result.ok(bookService.pageBooks(page, size, keyword));
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Book book) {
        boolean ok = bookService.updateBook(book);
        return ok ? Result.ok("修改成功", null) : Result.fail(400, "修改失败");
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Integer id, @RequestParam Integer status) {
        boolean ok = bookService.updateStatus(id, status);
        return ok ? Result.ok("状态已更新", null) : Result.fail(400, "状态更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        boolean ok = bookService.deleteBook(id);
        return ok ? Result.ok("删除成功", null) : Result.fail(400, "删除失败");
    }
}
