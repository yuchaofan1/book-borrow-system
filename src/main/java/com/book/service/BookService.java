package com.book.service;

import com.book.common.PageResult;
import com.book.entity.Book;
import java.util.List;

public interface BookService {
    boolean addBook(Book book);
    Book getBookById(Integer id);
    List<Book> listBook();
    PageResult<Book> pageBooks(int pageNo, int size, String keyword);
    boolean updateBook(Book book);
    boolean updateStatus(Integer id, Integer status);
    boolean deleteBook(Integer id);
}
