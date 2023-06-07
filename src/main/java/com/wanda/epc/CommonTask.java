package com.wanda.epc;

import com.wanda.epc.device.SideServiceDevice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * @program: iot_epc
 * @description: 汇纳客流采集
 * @author: liuruishuo
 * @create: 2022-11-08 17:07
 **/
@Slf4j
@Configuration
@EnableScheduling
public class CommonTask {

    @Autowired
    private SideServiceDevice sideServiceDevice;

    @Scheduled(cron = "0 0/5 * * * ?")
    public boolean processData() throws Exception {
        return sideServiceDevice.processData();
    }

}