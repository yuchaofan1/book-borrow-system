package com.book.mapper;

import com.book.entity.Borrow;
import java.util.List;

public interface BorrowMapper {
    int insertBorrow(Borrow borrow);
    Borrow selectById(Integer id);
    List<Borrow> selectByUserId(Integer userId);
    int updateReturnTime(Borrow borrow);
}
