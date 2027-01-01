package com.qiuhe.framework.handler;

import java.util.Date;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.qiuhe.common.utils.SecurityUtils;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class MyBatisPlusMetaObjectHandler implements MetaObjectHandler {
    @Override
    public void insertFill(MetaObject metaObject) {
        setFieldValByName("createBy", operator(), metaObject);
        setFieldValByName("createTime", new Date(), metaObject);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        setFieldValByName("updateBy", operator(), metaObject);
        setFieldValByName("updateTime", new Date(), metaObject);
    }

    private String operator() {
        Authentication auth = SecurityUtils.getAuthentication();
        // 定时任务等非登录场景统一标记为系统操作。
        return auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken
                ? "system" : auth.getName();
    }
}
