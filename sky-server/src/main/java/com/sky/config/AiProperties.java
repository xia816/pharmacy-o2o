package com.sky.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "sky.ai")
public class AiProperties {

    /** 总开关：关掉后自动走纯 FAQ 模式，演示不会翻车 */
    private boolean enabled = false;

    private String baseUrl = "https://api.deepseek.com";

    private String model = "deepseek-chat";

    private String apiKey = "";

    private int timeout = 15000;
}
