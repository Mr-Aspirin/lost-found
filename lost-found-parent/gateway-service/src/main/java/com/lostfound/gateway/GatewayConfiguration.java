package com.lostfound.gateway;

import com.lostfound.gateway.config.GatewayAuthProperties;
import com.lostfound.gateway.config.JwtProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({GatewayAuthProperties.class, JwtProperties.class})
public class GatewayConfiguration {
}
