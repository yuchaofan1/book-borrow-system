package com.book.service.impl;

import com.book.entity.Borrow;
import com.book.mapper.BorrowMapper;
import com.book.service.BorrowService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class BorrowServiceImpl implements BorrowService {
    @Resource
    private BorrowMapper borrowMapper;

    @Override
    public boolean borrowBook(Borrow borrow) {
        borrow.setBorrowTime(new Date());
        borrow.setReturnTime(null);
        return borrowMapper.insertBorrow(borrow) > 0;
    }

    @Override
    public boolean returnBook(Integer borrowId) {
        Borrow borrow = new Borrow();
        borrow.setId(borrowId);
        borrow.setReturnTime(new Date());
        return borrowMapper.updateReturnTime(borrow) > 0;
    }

    @Override
    public List<Borrow> getBorrowListByUserId(Integer userId) {
        return borrowMapper.selectByUserId(userId);
    }
}
