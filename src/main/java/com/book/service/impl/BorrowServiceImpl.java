package com.book.service.impl;

import com.book.common.PageResult;
import com.book.entity.Book;
import com.book.entity.Borrow;
import com.book.mapper.BookMapper;
import com.book.mapper.BorrowMapper;
import com.book.service.BorrowService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BorrowServiceImpl implements BorrowService {
    /** 借期天数，到期未还即为逾期 */
    private static final int BORROW_DAYS = 30;

    @Resource
    private BorrowMapper borrowMapper;
    @Resource
    private BookMapper bookMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean borrowBook(Borrow borrow) {
        if (borrow.getUserId() == null) {
            throw new IllegalArgumentException("借阅人不能为空");
        }
        Integer bookId = borrow.getBookId();
        Book book = bookMapper.selectById(bookId);
        if (book == null) return false;
        if (book.getStatus() != null && book.getStatus() == 0) {
            throw new IllegalArgumentException("该书已下架，暂不可借");
        }
        if (book.getStock() == null || book.getStock() <= 0) return false;
        if (borrowMapper.selectUnreturnedByUserAndBook(borrow.getUserId(), bookId) != null) {
            throw new IllegalArgumentException("你已借过这本书且尚未归还");
        }
        int rows = bookMapper.decreaseStock(bookId);
        if (rows == 0) return false;

        Date now = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.DAY_OF_MONTH, BORROW_DAYS);
        borrow.setBorrowTime(now);
        borrow.setDueTime(calendar.getTime());
        borrow.setReturnTime(null);
        int inserted = borrowMapper.insertBorrow(borrow);
        if (inserted == 0) {
            throw new RuntimeException("借阅记录写入失败");
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean returnBook(Integer borrowId, Integer currentUserId, String currentRole) {
        Borrow borrow = borrowMapper.selectById(borrowId);
        if (borrow == null) return false;
        if (!"admin".equals(currentRole) && !java.util.Objects.equals(borrow.getUserId(), currentUserId)) {
            throw new IllegalArgumentException("无权操作他人的借阅记录");
        }
        if (borrow.getReturnTime() != null) return false;
        borrow.setReturnTime(new Date());
        int rows = borrowMapper.updateReturnTime(borrow);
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

    @Override
    public PageResult<Borrow> pageAll(int pageNo, int size, Integer userId, Integer bookId, String status) {
        int page = Math.max(pageNo, 1);
        int pageSize = Math.min(Math.max(size, 1), 50);
        String st = status == null ? null : status.trim();
        long total = borrowMapper.countAllAdmin(userId, bookId, st);
        if (total == 0) {
            return new PageResult<>(0, Collections.emptyList());
        }
        List<Borrow> list = borrowMapper.selectAllAdmin(userId, bookId, st, (page - 1) * pageSize, pageSize);
        return new PageResult<>(total, list);
    }
}
