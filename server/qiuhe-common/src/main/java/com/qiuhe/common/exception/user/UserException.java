package com.qiuhe.common.exception.user;

import com.qiuhe.common.exception.base.BaseException;

/**
 * 用户信息异常类
 * 
 * @author Tenbing
 */
public class UserException extends BaseException {
    private static final long serialVersionUID = 1L;

    public UserException(String code, Object[] args) {
        super("user", code, args, null);
    }
}
