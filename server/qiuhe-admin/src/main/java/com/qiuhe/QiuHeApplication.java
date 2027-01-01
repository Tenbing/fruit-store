package com.qiuhe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/**
 * 启动程序
 * 
 * @author Tenbing
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class QiuHeApplication {
    public static void main(String[] args) {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(QiuHeApplication.class, args);
        System.out.print("""
                       __
                    \\ /_/
                  .--'--.
                 /       \\
                |         |   伟雄鲜果园启动成功
                 \\       /
                  '-._.-'
                """);
    }
}
