package com.qiuhe.framework.config;

import java.util.Properties;
import com.github.pagehelper.PageInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyBatisConfig {
    // 旧接口通过 startPage 发起分页，共享 MP 创建的 SqlSessionFactory。
    @Bean
    public PageInterceptor pageInterceptor() {
        Properties properties = new Properties();
        properties.setProperty("helperDialect", "mysql");
        PageInterceptor interceptor = new PageInterceptor();
        interceptor.setProperties(properties);
        return interceptor;
    }
}
