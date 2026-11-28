package com.book.entity;

import java.util.Date;
import lombok.Data;

@Data
public class User {
    private Integer id;
    private String username;
    private String password;
    private String name;
    private String role;
    /** 1 启用，0 禁用 */
    private Integer enabled;
    private Date createTime;
}
