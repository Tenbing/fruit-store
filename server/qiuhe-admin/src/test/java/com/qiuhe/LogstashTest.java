package com.qiuhe;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.classic.util.LogbackMDCAdapter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

class LogstashTest {
    private final LoggerContext context = new LoggerContext();

    private void configure(boolean enabled) throws Exception {
        context.setMDCAdapter(new LogbackMDCAdapter());
        context.putProperty("LOG_PATH", "target/test-logs");
        context.putProperty("LOGSTASH_ENABLED", Boolean.toString(enabled));
        context.start();
        JoranConfigurator config = new JoranConfigurator();
        config.setContext(context);
        config.doConfigure(getClass().getResource("/logback.xml"));
        assertNotNull(context.getLogger("ROOT").getAppender("file_info"));
    }

    @AfterEach
    void stop() {
        context.stop();
    }

    @Test
    void disablesNetworkAppender() throws Exception {
        configure(false);
        assertNull(context.getLogger("ROOT").getAppender("logstash"));
    }

    @Test
    void sendsJsonLineToLocalReceiver() throws Exception {
        try (ServerSocket receiver = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            receiver.setSoTimeout(5000);
            context.putProperty("LOGSTASH_DESTINATION", "127.0.0.1:" + receiver.getLocalPort());
            configure(true);
            assertNotNull(context.getLogger("ROOT").getAppender("logstash"));
            context.getLogger("com.qiuhe.test").info("日志测试");
            try (var socket = receiver.accept()) {
                socket.setSoTimeout(5000);
                var reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                var event = JsonMapper.builder().build().readTree(reader.readLine());
                assertEquals("qiuhe-admin", event.get("service").asString());
                assertEquals("日志测试", event.get("message").asString());
                // 先停发送端，避免关闭接收端后触发重连。
                context.stop();
            }
        }
    }
}
