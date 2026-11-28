package com.book.entity;

import java.util.Date;
import lombok.Data;

@Data
public class Book {
    private Integer id;
    private String bookName;
    private String author;
    private String publisher;
    private String category;
    private Integer stock;
    /** 1 上架，0 下架 */
    private Integer status;
    private Date createTime;
}
