package com.qiuhe.web.core.config;

import com.qiuhe.common.config.QiuHeConfig;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class OpenApiConfig {
    private final QiuHeConfig qiuHeConfig;

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("伟雄鲜果园接口文档")
                        .description("伟雄鲜果园后台服务接口说明")
                        .version(qiuHeConfig.getVersion()));
    }
}
