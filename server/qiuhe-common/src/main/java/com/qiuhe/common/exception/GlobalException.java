package com.qiuhe.common.exception;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;

/**
 * 全局异常
 * 
 * @author Tenbing
 */
@Getter
@NoArgsConstructor
@Accessors(chain = true)
public class GlobalException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * 错误提示
     */
    @Getter(onMethod_ = {@Override})
    @Setter
    private String message;

    /**
     * 错误明细，内部调试错误
     *
     * 和 {@link CommonResult#getDetailMessage()} 一致的设计
     */
    @Setter
    private String detailMessage;

    public GlobalException(String message) {
        this.message = message;
    }
}