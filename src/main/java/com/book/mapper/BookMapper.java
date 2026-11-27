package com.book.mapper;

import com.book.entity.Book;
import java.util.List;

public interface BookMapper {
    int insertBook(Book book);
    Book selectById(Integer id);
    List<Book> selectAll();
    int updateBook(Book book);
    int deleteById(Integer id);
    int decreaseStock(Integer id);
    int increaseStock(Integer id);
}
