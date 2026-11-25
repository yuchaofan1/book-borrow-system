package com.book.service;

import com.book.entity.Borrow;
import java.util.List;

public interface BorrowService {
    boolean borrowBook(Borrow borrow);
    boolean returnBook(Integer borrowId);
    List<Borrow> getBorrowListByUserId(Integer userId);
}
