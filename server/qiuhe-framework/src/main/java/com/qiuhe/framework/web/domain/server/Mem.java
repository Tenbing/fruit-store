package com.qiuhe.framework.web.domain.server;

import lombok.Setter;

import com.qiuhe.common.utils.Arith;

/**
 * 內存相关信息
 * 
 * @author Tenbing
 */
public class Mem {
    /**
     * 内存总量
     */
    @Setter
    private long total;

    /**
     * 已用内存
     */
    @Setter
    private long used;

    /**
     * 剩余内存
     */
    @Setter
    private long free;

    public double getTotal() {
        return Arith.div(total, (1024 * 1024 * 1024), 2);
    }

    public double getUsed() {
        return Arith.div(used, (1024 * 1024 * 1024), 2);
    }

    public double getFree() {
        return Arith.div(free, (1024 * 1024 * 1024), 2);
    }

    public double getUsage() {
        return Arith.mul(Arith.div(used, total, 4), 100);
    }
}
