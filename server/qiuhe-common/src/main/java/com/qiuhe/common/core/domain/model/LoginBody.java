package com.qiuhe.common.core.domain.model;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

/**
 * 用户登录对象
 * 
 * @author Tenbing
 */
@Getter
@Setter
@Schema(description = "登录参数")
public class LoginBody {
    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 用户密码
     */
    @Schema(description = "用户密码", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    /**
     * 验证码
     */
    @Schema(description = "验证码")
    private String code;

    /**
     * 唯一标识
     */
    @Schema(description = "验证码唯一标识")
    private String uuid;
}
