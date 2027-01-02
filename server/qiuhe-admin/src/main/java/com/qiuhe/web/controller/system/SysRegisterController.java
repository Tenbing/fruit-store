package com.qiuhe.web.controller.system;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.qiuhe.common.core.controller.BaseController;
import com.qiuhe.common.core.domain.AjaxResult;
import com.qiuhe.common.core.domain.model.RegisterBody;
import com.qiuhe.common.utils.StringUtils;
import com.qiuhe.framework.web.service.SysRegisterService;
import com.qiuhe.system.service.ISysConfigService;

/**
 * 注册验证
 * 
 * @author Tenbing
 */
@Tag(name = "用户注册")
@RestController
public class SysRegisterController extends BaseController {
    @Autowired
    private SysRegisterService registerService;

    @Autowired
    private ISysConfigService configService;

    @SecurityRequirements
    @Operation(summary = "注册用户")
    @PostMapping("/register")
    public AjaxResult register(@RequestBody RegisterBody user) {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser")))) {
            return error("当前系统没有开启注册功能！");
        }
        String msg = registerService.register(user);
        return StringUtils.isEmpty(msg) ? success() : error(msg);
    }
}
