package com.book.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Date;
import lombok.Data;

@Data
public class User {
    private Integer id;
    private String username;

    /**
     * 密码：允许请求里传进来（反序列化），但不允许出现在响应里（序列化）。
     * 用 @JsonIgnore 会把两边一起关掉，登录请求的密码会被直接忽略，所以必须用 WRITE_ONLY。
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String name;
    private String role;
    private Date createTime;
}
