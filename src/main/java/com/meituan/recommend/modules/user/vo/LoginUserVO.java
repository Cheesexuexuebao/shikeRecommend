package com.meituan.recommend.modules.user.vo;

import lombok.Data;

@Data
public class LoginUserVO {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String token;
}
