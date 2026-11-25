package com.book.entity;

import java.util.Date;
import lombok.Data;

@Data
public class Book {
    private Integer id;
    private String bookName;
    private String author;
    private String publisher;
    private Integer stock;
    private Date createTime;
}
