package com.wanda.epc.device;

import com.alibaba.fastjson.JSON;
import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.service.IEnergyService;
import com.wanda.epc.util.ConvertUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @author LianYanFei
 * @version 1.0
 * @project iot-epc-module
 * @description 能源管理
 * @date 2023/5/19 10:00:41
 */
@Service
@Slf4j
public class SideServiceDevice extends BaseDevice {

    @Autowired
    private IEnergyService energyService;

    @Value("${wd.projectId}")
    private String projectId;

    @Value("${epc.gatewayId}")
    private String gatewayId;

    @Override
    public void sendMessage(DeviceMessage dm) {
        if (dm != null) {
            log.info("开始同步{}的数据值为{},", dm.getEqId() + dm.getParamId(), dm.getValue());
            commonDevice.sendMessage(dm);
        }
    }

    @Override
    public boolean processData() throws Exception {
        log.info("=====================开始进行能耗采集=====================");
        energyService.syncPower(null);
        Set<String> keys = redisUtil.scan(this.projectId + "." + this.gatewayId + ".*");
        if (!CollectionUtils.isEmpty(keys)) {
            Map<String, BigDecimal> powerMap = energyService.getPowerMap(LocalDateTime.now());
            for (String key : keys) {
                DeviceMessage dm = JSON.parseObject(JSON.toJSONString(redisUtil.get(key)), DeviceMessage.class);
                if (dm == null) {
                    continue;
                }
                if (Objects.equals(dm.getOutParamId(), "EMCU_DailyAccE")) {
                    BigDecimal dayPower = powerMap.get("dayPower");
                    log.info("=========日能耗：{}", dayPower);
                    dm.setValue(String.valueOf(dayPower));
                    dm.setUpdateTime(ConvertUtil.getNowDateTime("yyyyMMddHHmmss"));
                    sendMessage(dm);
                } else if (Objects.equals(dm.getOutParamId(), "EMCU_MonthlyAccE")) {
                    BigDecimal monthPower = powerMap.get("monthPower");
                    log.info("=========月能耗：{}", monthPower);
                    dm.setValue(String.valueOf(monthPower));
                    dm.setUpdateTime(ConvertUtil.getNowDateTime("yyyyMMddHHmmss"));
                    sendMessage(dm);
                } else if (Objects.equals(dm.getOutParamId(), "EMCU_YearlyAccE")) {
                    BigDecimal yearPower = powerMap.get("monthPower");
                    log.info("=========年能耗：{}", yearPower);
                    dm.setValue(String.valueOf(yearPower));
                    dm.setUpdateTime(ConvertUtil.getNowDateTime("yyyyMMddHHmmss"));
                    sendMessage(dm);
                }
            }
        }
        log.info("=====================能耗采集完成=====================");
        return true;
    }

    @Override
    public void dispatchCommand(String meter, Integer funcid, String value, String message) throws Exception {

    }

    @Override
    public boolean processData(String... obj) throws Exception {
        return false;
    }

}