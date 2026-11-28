package com.book.service.impl;

import com.book.entity.Book;
import com.book.entity.Borrow;
import com.book.mapper.BookMapper;
import com.book.mapper.BorrowMapper;
import com.book.service.BorrowService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BorrowServiceImpl implements BorrowService {
    @Resource
    private BorrowMapper borrowMapper;
    @Resource
    private BookMapper bookMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean borrowBook(Borrow borrow) {
        Integer bookId = borrow.getBookId();          // 取出要借的书
        Book book = bookMapper.selectById(bookId);    // 查这本书
        if (book == null) return false;               // 查不到就失败
        if (book.getStock() == null || book.getStock() <= 0)
            return false;   // 没库存就失败
        if(borrow.getUserId()==null)
            return false;
        if (borrowMapper.selectUnreturnedByUserAndBook(borrow.getUserId(), bookId) != null)
        {
            return false;
        }
        int rows = bookMapper.decreaseStock(bookId);  // 扣库存，拿影响行数

        if (rows == 0) return false;// 一行没改到 = 被别人抢光了
        borrow.setBorrowTime(new Date());             // 原来的三行，接在这里
        borrow.setReturnTime(null);
        int inserted = borrowMapper.insertBorrow(borrow);
//        if (true) throw new RuntimeException("故意失败");测试：Spring 收到异常后把这次事务整体撤销，库存**回滚回 2**，记录也没插入。这就是事务的价值：没有事务时，这里会留下 “库存 1、无记录” 的坏数据。
        if (inserted == 0) {
            throw new RuntimeException("借阅记录写入失败");
        }
        return true;
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean returnBook(Integer borrowId) {
        Borrow borrow = borrowMapper.selectById(borrowId);
        if (borrow == null) return false;
        if (borrow.getReturnTime() != null) return false;
        borrow.setReturnTime(new Date());
        int rows =borrowMapper.updateReturnTime(borrow);
        if (rows == 0) return false;
        int stocked = bookMapper.increaseStock(borrow.getBookId());
        if (stocked == 0) {
            throw new RuntimeException("库存回补失败");
        }

        return true;
    }

    @Override
    public List<Borrow> getBorrowListByUserId(Integer userId) {
        return borrowMapper.selectByUserId(userId);
    }
}
