package com.book.service.impl;

import com.book.common.PageResult;
import com.book.entity.Book;
import com.book.mapper.BookMapper;
import com.book.service.BookService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Service
public class BookServiceImpl implements BookService {
    @Resource
    private BookMapper bookMapper;

    @Override
    public boolean addBook(Book book) {
        if (book.getBookName() == null || book.getBookName().trim().isEmpty()) {
            throw new IllegalArgumentException("书名不能为空");
        }
        if (book.getStock() == null || book.getStock() < 0) {
            throw new IllegalArgumentException("库存不能为空且不能为负数");
        }
        book.setBookName(book.getBookName().trim());
        book.setCategory(book.getCategory() == null || book.getCategory().trim().isEmpty()
                ? "未分类" : book.getCategory().trim());
        book.setStatus(book.getStatus() == null ? 1 : book.getStatus());
        book.setCreateTime(new Date());
        return bookMapper.insertBook(book) > 0;
    }

    @Override
    public Book getBookById(Integer id) {
        return bookMapper.selectById(id);
    }

    @Override
    public List<Book> listBook() {
        return bookMapper.selectAll();
    }

    @Override
    public PageResult<Book> pageBooks(int pageNo, int size, String keyword) {
        int page = Math.max(pageNo, 1);
        int pageSize = Math.min(Math.max(size, 1), 50);
        String kw = keyword == null ? null : keyword.trim();
        long total = bookMapper.countByKeyword(kw);
        if (total == 0) {
            return new PageResult<>(0, Collections.emptyList());
        }
        List<Book> list = bookMapper.selectPage(kw, (page - 1) * pageSize, pageSize);
        return new PageResult<>(total, list);
    }

    @Override
    public boolean updateBook(Book book) {
        if (book.getBookName() == null || book.getBookName().trim().isEmpty()) {
            throw new IllegalArgumentException("书名不能为空");
        }
        if (book.getStock() == null || book.getStock() < 0) {
            throw new IllegalArgumentException("库存不能为空且不能为负数");
        }
        book.setBookName(book.getBookName().trim());
        book.setCategory(book.getCategory() == null || book.getCategory().trim().isEmpty()
                ? "未分类" : book.getCategory().trim());
        book.setStatus(book.getStatus() == null ? 1 : book.getStatus());
        return bookMapper.updateBook(book) > 0;
    }

    @Override
    public boolean updateStatus(Integer id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new IllegalArgumentException("上下架状态只能是 0 或 1");
        }
        return bookMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean deleteBook(Integer id) {
        return bookMapper.deleteById(id) > 0;
    }
}
