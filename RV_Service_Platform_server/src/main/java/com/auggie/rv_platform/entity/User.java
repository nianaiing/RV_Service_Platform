package com.auggie.rv_platform.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;
import java.sql.Timestamp;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Alias("User")
public class User {
    private Integer userId;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String role;
    private String realName;
    private String idCard;
    private String avatarUrl;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;
}
