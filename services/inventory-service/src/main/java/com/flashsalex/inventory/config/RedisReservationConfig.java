package com.flashsalex.inventory.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;

@Configuration
public class RedisReservationConfig {
    @Bean
    public DefaultRedisScript<java.util.List> reserveStockScript() {
        DefaultRedisScript<java.util.List> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("scripts/reserve-stock.lua"));
        script.setResultType(java.util.List.class);
        return script;
    }
}
