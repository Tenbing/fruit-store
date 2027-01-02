package com.qiuhe.system.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;
import lombok.ToString;
import lombok.NoArgsConstructor;

import com.qiuhe.common.utils.StringUtils;

/**
 * 缓存信息
 * 
 * @author Tenbing
 */
@Data
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@Schema(description = "缓存信息")
public class SysCache {
    /** 缓存名称 */
    @Schema(description = "缓存名称")
    private String cacheName = "";

    /** 缓存键名 */
    @Schema(description = "缓存键名")
    private String cacheKey = "";

    /** 缓存内容 */
    @Schema(description = "缓存内容")
    private String cacheValue = "";

    /** 备注 */
    @Schema(description = "备注")
    private String remark = "";

    public SysCache(String cacheName, String remark) {
        this.cacheName = cacheName;
        this.remark = remark;
    }

    public SysCache(String cacheName, String cacheKey, String cacheValue) {
        this.cacheName = StringUtils.replace(cacheName, ":", "");
        this.cacheKey = StringUtils.replace(cacheKey, cacheName, "");
        this.cacheValue = cacheValue;
    }
}
