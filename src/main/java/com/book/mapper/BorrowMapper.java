package com.book.mapper;

import com.book.entity.Borrow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BorrowMapper {
    int insertBorrow(Borrow borrow);
    Borrow selectById(Integer id);
    List<Borrow> selectByUserId(Integer userId);
    List<Borrow> selectAllAdmin(@Param("userId") Integer userId,
                                @Param("bookId") Integer bookId,
                                @Param("status") String status,
                                @Param("offset") int offset,
                                @Param("size") int size);
    long countAllAdmin(@Param("userId") Integer userId,
                       @Param("bookId") Integer bookId,
                       @Param("status") String status);
    int updateReturnTime(Borrow borrow);
    Borrow selectUnreturnedByUserAndBook(@Param("userId") Integer userId,
                                         @Param("bookId") Integer bookId);
}
