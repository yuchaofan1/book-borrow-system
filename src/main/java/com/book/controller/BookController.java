package com.book.controller;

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
    public String add(@RequestBody Book book){
        boolean ok = bookService.addBook(book);
        return ok ? "新增图书成功" : "新增失败";
    }

    @GetMapping("/{id}")
    public Book getById(@PathVariable Integer id){
        return bookService.getBookById(id);
    }

    @GetMapping("/list")
    public List<Book> list(){
        return bookService.listBook();
    }

    @PutMapping("/update")
    public String update(@RequestBody Book book){
        boolean ok = bookService.updateBook(book);
        return ok ? "修改成功" : "修改失败";
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Integer id){
        boolean ok = bookService.deleteBook(id);
        return ok ? "删除成功" : "删除失败";
    }
}
