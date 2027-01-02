package com.qiuhe.common.core.domain.entity;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import jakarta.validation.constraints.*;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qiuhe.common.annotation.Excel;
import com.qiuhe.common.annotation.Excel.ColumnType;
import com.qiuhe.common.annotation.Excel.Type;
import com.qiuhe.common.annotation.Excels;
import com.qiuhe.common.core.domain.BaseEntity;
import com.qiuhe.common.utils.SecurityUtils;
import com.qiuhe.common.xss.Xss;

/**
 * 用户对象 sys_user
 * 
 * @author Tenbing
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "用户")
public class SysUser extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @Excel(name = "用户序号", type = Type.EXPORT, cellType = ColumnType.NUMERIC, prompt = "用户编号")
    @Schema(description = "用户ID")
    private Long userId;

    /** 部门ID */
    @Excel(name = "部门编号", type = Type.IMPORT)
    @Schema(description = "部门ID")
    private Long deptId;

    /** 用户账号 */
    @Excel(name = "登录名称")
    @Getter(onMethod_ = {
            @Xss(message = "用户账号不能包含脚本字符"),
            @NotBlank(message = "用户账号不能为空"),
            @Size(min = 0, max = 30, message = "用户账号长度不能超过30个字符")
    })
    @Schema(description = "用户账号")
    private String userName;

    /** 用户昵称 */
    @Excel(name = "用户名称")
    @Getter(onMethod_ = {
            @Xss(message = "用户昵称不能包含脚本字符"),
            @Size(min = 0, max = 30, message = "用户昵称长度不能超过30个字符")
    })
    @Schema(description = "用户昵称")
    private String nickName;

    /** 用户邮箱 */
    @Excel(name = "用户邮箱")
    @Getter(onMethod_ = {
            @Email(message = "邮箱格式不正确"),
            @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    })
    @Schema(description = "用户邮箱")
    private String email;

    /** 手机号码 */
    @Excel(name = "手机号码", cellType = ColumnType.TEXT)
    @Getter(onMethod_ = {@Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")})
    @Schema(description = "手机号码")
    private String phonenumber;

    /** 用户性别 */
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    @Schema(description = "用户性别")
    private String sex;

    /** 用户头像 */
    @Schema(description = "用户头像")
    private String avatar;

    /** 密码 */
    @Getter(onMethod_ = {@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)})
    @Schema(description = "密码", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    /** 账号状态（0正常 1停用） */
    @Excel(name = "账号状态", readConverterExp = "0=正常,1=停用")
    @Schema(description = "账号状态（0正常 1停用）")
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    @Schema(description = "删除标志（0代表存在 2代表删除）")
    private String delFlag;

    /** 最后登录IP */
    @Excel(name = "最后登录IP", type = Type.EXPORT)
    @Schema(description = "最后登录IP")
    private String loginIp;

    /** 最后登录时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "最后登录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Type.EXPORT)
    @Schema(description = "最后登录时间")
    private Date loginDate;

    /** 密码最后更新时间 */
    @Schema(description = "密码最后更新时间")
    private Date pwdUpdateDate;

    /** 部门对象 */
    @Excels({
        @Excel(name = "部门名称", targetAttr = "deptName", type = Type.EXPORT),
        @Excel(name = "部门负责人", targetAttr = "leader", type = Type.EXPORT)
    })
    @Schema(description = "部门对象")
    private SysDept dept;

    /** 角色对象 */
    @Schema(description = "角色对象")
    private List<SysRole> roles;

    /** 角色组 */
    @Schema(description = "角色组")
    private Long[] roleIds;

    /** 岗位组 */
    @Schema(description = "岗位组")
    private Long[] postIds;

    /** 角色ID */
    @Schema(description = "角色ID")
    private Long roleId;

    public SysUser(Long userId) {
        this.userId = userId;
    }

    public boolean isAdmin() {
        return SecurityUtils.isAdmin(this.userId);
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("userId", getUserId())
            .append("deptId", getDeptId())
            .append("userName", getUserName())
            .append("nickName", getNickName())
            .append("email", getEmail())
            .append("phonenumber", getPhonenumber())
            .append("sex", getSex())
            .append("avatar", getAvatar())
            .append("password", getPassword())
            .append("status", getStatus())
            .append("delFlag", getDelFlag())
            .append("loginIp", getLoginIp())
            .append("loginDate", getLoginDate())
            .append("pwdUpdateDate", getPwdUpdateDate())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .append("dept", getDept())
            .toString();
    }
}
