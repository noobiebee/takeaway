package com.example.takeaway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 统一端口配置校验：全项目只使用 server.port 指定的 HTTP 端口。
 * 默认 8080，可通过环境变量 SERVER_PORT 覆盖。
 */
@Component
public class PortConfigValidator {

    private final int port;

    public PortConfigValidator(@Value("${server.port:8080}") int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalStateException("server.port 必须在 1~65535 之间，当前值：" + port);
        }
        this.port = port;
    }

    public int getPort() {
        return port;
    }
}
