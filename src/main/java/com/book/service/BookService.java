package com.book.service;

import com.book.entity.Book;
import java.util.List;

public interface BookService {
    boolean addBook(Book book);
    Book getBookById(Integer id);
    List<Book> listBook();
    boolean updateBook(Book book);
    boolean deleteBook(Integer id);
}
