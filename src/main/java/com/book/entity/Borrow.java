package com.book.entity;

import java.util.Date;
import lombok.Data;

@Data
public class Borrow {
    private Integer id;
    private Integer userId;
    private Integer bookId;
    private Date borrowTime;
    private Date dueTime;
    private Date returnTime;
}
