package com.book.mapper;

import com.book.entity.Book;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BookMapper {
    int insertBook(Book book);
    Book selectById(Integer id);
    List<Book> selectAll();
    List<Book> selectPage(@Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("size") int size);
    long countByKeyword(@Param("keyword") String keyword);
    int updateBook(Book book);
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);
    int deleteById(Integer id);
    int decreaseStock(Integer id);
    int increaseStock(Integer id);
}
