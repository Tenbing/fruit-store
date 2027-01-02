package com.qiuhe.common.core.domain.entity;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.qiuhe.common.annotation.Excel;
import com.qiuhe.common.annotation.Excel.ColumnType;
import com.qiuhe.common.constant.UserConstants;
import com.qiuhe.common.core.domain.BaseEntity;

/**
 * 字典数据表 sys_dict_data
 * 
 * @author Tenbing
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "字典数据")
public class SysDictData extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 字典编码 */
    @Excel(name = "字典编码", cellType = ColumnType.NUMERIC)
    @Schema(description = "字典编码")
    private Long dictCode;

    /** 字典排序 */
    @Excel(name = "字典排序", cellType = ColumnType.NUMERIC)
    @Schema(description = "字典排序")
    private Long dictSort;

    /** 字典标签 */
    @Excel(name = "字典标签")
    @Getter(onMethod_ = {
            @NotBlank(message = "字典标签不能为空"),
            @Size(min = 0, max = 100, message = "字典标签长度不能超过100个字符")
    })
    @Schema(description = "字典标签")
    private String dictLabel;

    /** 字典键值 */
    @Excel(name = "字典键值")
    @Getter(onMethod_ = {
            @NotBlank(message = "字典键值不能为空"),
            @Size(min = 0, max = 100, message = "字典键值长度不能超过100个字符")
    })
    @Schema(description = "字典键值")
    private String dictValue;

    /** 字典类型 */
    @Excel(name = "字典类型")
    @Getter(onMethod_ = {
            @NotBlank(message = "字典类型不能为空"),
            @Size(min = 0, max = 100, message = "字典类型长度不能超过100个字符")
    })
    @Schema(description = "字典类型")
    private String dictType;

    /** 样式属性（其他样式扩展） */
    @Getter(onMethod_ = {@Size(min = 0, max = 100, message = "样式属性长度不能超过100个字符")})
    @Schema(description = "样式属性（其他样式扩展）")
    private String cssClass;

    /** 表格字典样式 */
    @Schema(description = "表格字典样式")
    private String listClass;

    /** 是否默认（Y是 N否） */
    @Excel(name = "是否默认", readConverterExp = "Y=是,N=否")
    @Schema(description = "是否默认（Y是 N否）")
    private String isDefault;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    @Schema(description = "状态（0正常 1停用）")
    private String status;

    public boolean getDefault() {
        return UserConstants.YES.equals(this.isDefault);
    }

    
    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("dictCode", getDictCode())
            .append("dictSort", getDictSort())
            .append("dictLabel", getDictLabel())
            .append("dictValue", getDictValue())
            .append("dictType", getDictType())
            .append("cssClass", getCssClass())
            .append("listClass", getListClass())
            .append("isDefault", getIsDefault())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
