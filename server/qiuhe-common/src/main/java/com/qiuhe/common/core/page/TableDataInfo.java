package com.qiuhe.common.core.page;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;
import lombok.ToString;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 表格分页数据对象
 * 
 * @author Tenbing
 */
@Data
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@Schema(description = "分页响应")
public class TableDataInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    @Schema(description = "总记录数")
    private long total;

    /** 列表数据 */
    @Schema(description = "列表数据")
    private List<?> rows;

    /** 消息状态码 */
    @Schema(description = "消息状态码")
    private int code;

    /** 消息内容 */
    @Schema(description = "消息内容")
    private String msg;

    /**
     * 分页
     * 
     * @param list 列表数据
     * @param total 总记录数
     */
    public TableDataInfo(List<?> list, long total) {
        this.rows = list;
        this.total = total;
    }
}
