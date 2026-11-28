package com.book.service;

import com.book.common.PageResult;
import com.book.entity.Borrow;
import java.util.List;

public interface BorrowService {
    boolean borrowBook(Borrow borrow);
    boolean returnBook(Integer borrowId, Integer currentUserId, String currentRole);
    List<Borrow> getBorrowListByUserId(Integer userId);
    PageResult<Borrow> pageAll(int pageNo, int size, Integer userId, Integer bookId, String status);
}
