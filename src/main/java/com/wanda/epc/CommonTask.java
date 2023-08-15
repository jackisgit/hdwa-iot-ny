package com.wanda.epc;

import com.wanda.epc.device.SideServiceDevice;
import com.wanda.epc.device.TemperatureHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * <p>
 * 能源定时任务
 * </p>
 *
 * @author chenxin
 * @since 2023/6/7
 */
@Slf4j
@Configuration
@EnableScheduling
public class CommonTask {

    @Autowired
    private SideServiceDevice sideServiceDevice;

    @Autowired
    private TemperatureHandler temperatureHandler;

    /**
     * 日能耗、月能耗、年能耗采集
     *
     * @return
     * @throws Exception
     */
    @Scheduled(cron = "${task.power}")
    public boolean processData() throws Exception {
        return sideServiceDevice.processData();
    }

    /**
     * 环境温度数据同步
     *
     * @throws Exception
     */
    @Scheduled(cron = "${task.temperature}")
    public void processData2() throws Exception {
        temperatureHandler.processData();
    }

}