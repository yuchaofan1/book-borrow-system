package com.book.common;

import java.util.List;
import lombok.Data;

@Data
public class PageResult<T> {
    private long total;
    private List<T> list;

    public PageResult() {
    }

    public PageResult(long total, List<T> list) {
        this.total = total;
        this.list = list;
    }
}
