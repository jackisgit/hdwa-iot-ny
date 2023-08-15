package com.wanda.epc.device;

import com.wanda.epc.service.IEnergyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author LianYanFei
 * @version 1.0
 * @description 环境品质定时任务
 * @date 2023/2/28 14:00:33
 */
@Service
@Slf4j
public class TemperatureHandler {

    @Autowired
    private IEnergyService energyService;

    /**
     * 环境温度数据同步
     *
     * @throws Exception
     */
    public void processData() throws Exception {
        log.info("=====================开始进行环境温度数据采集=====================");
        energyService.syncFloorTemperature();
        log.info("=====================环境温度数据采集完成=====================");
    }

}