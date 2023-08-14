package com.wanda.epc.common;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * <p>
 * 温控点位配置
 * </p>
 *
 * @author chenxin
 * @since 2023/6/1
 */
@Configuration
@ConfigurationProperties(prefix = "temperature.control")
//@PropertySource(encoding = "UTF-8", value = "classpath:application-${spring.profiles.active}.yml")
@Data
public class TemperatureControlProperties {

    private String url;

    private String formData;

    private Map<String, String> floorMap;

    private Map<String, String> pointMap;

}