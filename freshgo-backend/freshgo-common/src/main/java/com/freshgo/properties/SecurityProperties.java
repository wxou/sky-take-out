package com.freshgo.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * FreshGo Web 安全边界配置。
 */
@Component
@ConfigurationProperties(prefix = "freshgo.security")
@Data
public class SecurityProperties {

    /**
     * 仅供本地联调使用，生产环境必须保持关闭。
     */
    private boolean devLoginEnabled = false;

    /**
     * 管理端允许的跨域来源模式，默认只允许本机开发地址。
     */
    private List<String> allowedOriginPatterns = new ArrayList<>(
            Collections.singletonList("http://localhost:*")
    );
}
