package com.qiuhe.web.core.config;

import com.qiuhe.common.config.QiuHeConfig;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.info.Info;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 接口配置
 *
 * @author Tenbing
 */
@Configuration
@RequiredArgsConstructor
public class OpenApiConfig {
    private static final String BEARER = "bearerAuth";

    private final QiuHeConfig qiuHeConfig;

    @Bean
    public OpenAPI openApi() {
        SecurityScheme jwt = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");
        return new OpenAPI()
                .components(new Components().addSecuritySchemes(BEARER, jwt))
                .addSecurityItem(new SecurityRequirement().addList(BEARER))
                .info(new Info()
                        .title("伟雄鲜果园接口文档")
                        .description("伟雄鲜果园后台服务接口说明")
                        .version(qiuHeConfig.getVersion()));
    }
}
