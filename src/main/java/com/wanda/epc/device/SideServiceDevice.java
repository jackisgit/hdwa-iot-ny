package com.wanda.epc.device;

import com.alibaba.fastjson.JSON;
import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.service.IEnergyStatisticalService;
import com.wanda.epc.util.ConvertUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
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
    private IEnergyStatisticalService energyStatisticalService;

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
        Set<String> keys = redisUtil.scan(this.projectId + "." + this.gatewayId + ".*");
        if (!CollectionUtils.isEmpty(keys)) {
            LocalDate nowDate = LocalDate.now();
            for (String key : keys) {
                DeviceMessage dm = JSON.parseObject(JSON.toJSONString(redisUtil.get(key)), DeviceMessage.class);
                if (dm == null) {
                    continue;
                }
                if (Objects.equals(dm.getOutParamId(), "EMCU_DailyAccE")) {
                    BigDecimal day = energyStatisticalService.getDay(nowDate);
                    log.info("=========日能耗：{}", day);
                    dm.setValue(String.valueOf(day));
                    dm.setUpdateTime(ConvertUtil.getNowDateTime("yyyyMMddHHmmss"));
                    sendMessage(dm);
                } else if (Objects.equals(dm.getOutParamId(), "EMCU_MonthlyAccE")) {
                    BigDecimal month = energyStatisticalService.getMonth(nowDate.getYear(), nowDate.getMonth().getValue());
                    log.info("=========月能耗：{}", month);
                    dm.setValue(String.valueOf(month));
                    dm.setUpdateTime(ConvertUtil.getNowDateTime("yyyyMMddHHmmss"));
                    sendMessage(dm);
                } else if (Objects.equals(dm.getOutParamId(), "EMCU_YearlyAccE")) {
                    BigDecimal year = energyStatisticalService.getYear(nowDate.getYear());
                    log.info("=========年能耗：{}", year);
                    dm.setValue(String.valueOf(year));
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