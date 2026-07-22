package com.commitlens.core.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "commitlens.security")
public record SecurityProperties(String jwtSecret, long jwtExpirationMs) {
}
