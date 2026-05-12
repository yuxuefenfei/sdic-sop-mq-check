package com.sdic.sopmqcheck.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@Setter
@Getter
@ConfigurationProperties(prefix = "broker-info")
public class BrokerInfoProperties {

    private String nameServer;

    public void validate() {
        if (!StringUtils.hasText(nameServer)) {
            throw new IllegalArgumentException("name-server must not be empty");
        }
    }
}
