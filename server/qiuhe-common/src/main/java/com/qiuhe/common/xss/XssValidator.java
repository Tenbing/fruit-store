package com.qiuhe.common.xss;

import com.qiuhe.common.utils.StringUtils;
import com.qiuhe.common.utils.html.EscapeUtil;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 自定义xss校验注解实现
 * 
 * @author Tenbing
 */
public class XssValidator implements ConstraintValidator<Xss, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if (StringUtils.isBlank(value)) {
            return true;
        }
        return !containsHtml(value);
    }

    public static boolean containsHtml(String value) {
        // 如果清洗后和原文不一致，说明包含危险内容
        String cleaned = EscapeUtil.clean(value);
        return !cleaned.equals(value);
    }
}