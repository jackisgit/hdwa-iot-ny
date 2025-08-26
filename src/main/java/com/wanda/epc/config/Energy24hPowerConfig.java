package com.wanda.epc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author abao
 * @since 2025/8/25
 */
@Component
@ConfigurationProperties(prefix = "energy")
public class Energy24hPowerConfig {

    private List<Integer> power24h;

    public List<Integer> getPower24h() {
        return power24h;
    }

    public void setPower24h(List<Integer> power24h) {
        this.power24h = power24h;
    }

}
