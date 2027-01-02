package com.qiuhe.system.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 公告已读记录表 sys_notice_read
 *
 * @author Tenbing
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "公告已读记录")
public class SysNoticeRead {
    /** 主键 */
    @Schema(description = "主键")
    private Long readId;

    /** 公告ID */
    @Schema(description = "公告ID")
    private Long noticeId;

    /** 用户ID */
    @Schema(description = "用户ID")
    private Long userId;

    /** 阅读时间 */
    @Schema(description = "阅读时间")
    private Date readTime;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("readId", getReadId())
            .append("noticeId", getNoticeId())
            .append("userId", getUserId())
            .append("readTime", getReadTime())
            .toString();
    }
}
