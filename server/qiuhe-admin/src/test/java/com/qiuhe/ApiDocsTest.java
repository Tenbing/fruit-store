package com.qiuhe;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.regex.Pattern;
import com.alibaba.druid.spring.boot4.autoconfigure.DruidDataSourceAutoConfigure;
import com.qiuhe.common.config.QiuHeConfig;
import com.qiuhe.common.core.redis.RedisCache;
import com.qiuhe.framework.config.ResourcesConfig;
import com.qiuhe.framework.config.SecurityConfig;
import com.qiuhe.framework.config.properties.PermitAllUrlProperties;
import com.qiuhe.framework.interceptor.impl.SameUrlDataInterceptor;
import com.qiuhe.framework.security.filter.JwtAuthenticationTokenFilter;
import com.qiuhe.framework.security.handle.AuthenticationEntryPointImpl;
import com.qiuhe.framework.security.handle.LogoutSuccessHandlerImpl;
import com.qiuhe.framework.web.service.TokenService;
import com.qiuhe.web.core.config.OpenApiConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.ClassUtils;
import org.springframework.context.annotation.Import;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

class ApiDocsTest {
    private final JsonMapper json = JsonMapper.builder().build();
    private final HttpClient client = HttpClient.newHttpClient();
    private URI base;

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class, DruidDataSourceAutoConfigure.class})
    @Import({OpenApiConfig.class, QiuHeConfig.class, SecurityConfig.class, ResourcesConfig.class,
            PermitAllUrlProperties.class, AuthenticationEntryPointImpl.class, LogoutSuccessHandlerImpl.class,
            JwtAuthenticationTokenFilter.class, TokenService.class, RedisCache.class, SameUrlDataInterceptor.class})
    static class DocsApplication {
        // 仅注册真实接口签名，避免创建数据库、验证码和调度服务。
        @Bean
        static BeanFactoryPostProcessor controllers() {
            return factory -> {
                var scanner = new ClassPathScanningCandidateComponentProvider(false);
                scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
                for (var bean : scanner.findCandidateComponents("com.qiuhe")) {
                    String name = bean.getBeanClassName();
                    var type = ClassUtils.resolveClassName(name, factory.getBeanClassLoader());
                    factory.registerSingleton(name, BeanUtils.instantiateClass(type));
                }
            };
        }
    }

    private ConfigurableApplicationContext start(String profile) {
        var context = new SpringApplicationBuilder(DocsApplication.class).run(
                "--spring.profiles.active=" + profile, "--server.address=127.0.0.1", "--server.port=0",
                "--spring.main.banner-mode=off", "--spring.quartz.auto-startup=false",
                "--spring.data.redis.host=127.0.0.1", "--spring.data.redis.password=",
                "--token.secret=local-docs-test", "--logging.level.com.qiuhe=warn");
        base = URI.create("http://127.0.0.1:" + context.getEnvironment().getRequiredProperty("local.server.port"));
        return context;
    }

    private String get(String path) throws Exception {
        var request = HttpRequest.newBuilder(base.resolve(path)).timeout(Duration.ofSeconds(20)).build();
        var result = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, result.statusCode(), path);
        return result.body();
    }

    @Test
    void devServesUiAndGroupedOpenApi() throws Exception {
        try (var context = start("dev")) {
            String html = get("/doc.html");
            var script = Pattern.compile("src=\"[./]*(webjars/knife4j/[^\"]+\\.js)\"").matcher(html);
            assertTrue(script.find(), html.substring(0, Math.min(350, html.length())));
            assertTrue(get("/" + script.group(1)).length() > 200);
            String discovery = get("/v3/api-docs/swagger-config");
            for (String group : List.of("auth", "system", "common", "monitor", "tool")) {
                String path = "/v3/api-docs/" + group;
                assertTrue(discovery.contains(path), discovery);
                var doc = json.readTree(get(path));
                assertFalse(doc.path("paths").isEmpty(), group);
                assertEquals("bearer", doc.at("/components/securitySchemes/bearerAuth/scheme").asString());
                if ("auth".equals(group)) {
                    var login = doc.at("/paths/~1login/post");
                    assertEquals("登录并获取令牌", login.path("summary").asString());
                    assertTrue(login.path("security").isArray() && login.path("security").isEmpty());
                    assertTrue(doc.at("/components/schemas/LoginBody/properties/password/writeOnly").asBoolean());
                }
                if ("system".equals(group)) {
                    assertTrue(doc.at("/paths/~1system~1user~1list").has("get"));
                    assertFalse(doc.path("paths").has("/login"));
                }
            }
            assertEquals(401, json.readTree(get("/system/user/list")).path("code").asInt());
        }
    }

    @Test
    void prodDeniesDocumentationBeforeStaticResources() throws Exception {
        try (var context = start("prod")) {
            for (String path : List.of("/doc.html", "/webjars/knife4j/5/test.js", "/v3/api-docs",
                    "/v3/api-docs.yaml", "/v3/api-docs/swagger-config", "/v3/api-docs/system")) {
                assertEquals(401, json.readTree(get(path)).path("code").asInt(), path);
            }
        }
    }
}
