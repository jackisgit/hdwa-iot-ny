package com.wanda.epc;

import com.alibaba.fastjson.JSON;
import com.wanda.epc.common.RedisUtil;
import com.wanda.epc.device.CommonDevice;
import com.wanda.epc.device.SideServiceDevice;
import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.util.ConvertUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.util.CollectionUtils;

import java.util.Set;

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
    private CommonDevice device;

    @Autowired
    RedisUtil redisUtil;

    @Value("${wd.projectId}")
    private String projectId;

    @Value("${epc.gatewayId}")
    private String gatewayId;

    @Autowired
    private SideServiceDevice sideServiceDevice;

    @Scheduled(cron = "0/20 * * * * ?")
    public boolean processData() throws Exception {
        return sideServiceDevice.processData();
    }

    @Scheduled(cron = "0 0/3 * * * ?")
    public boolean processDataSync() throws Exception {
        Set<String> keys = redisUtil.scan("data." + projectId + "." + gatewayId + ".*");
        if (!CollectionUtils.isEmpty(keys)) {//data.开头的
            for (String key : keys) {
                DeviceMessage dm = JSON.parseObject(JSON.toJSONString(redisUtil.get(key)), DeviceMessage.class);
                log.info("开始同步{}的数据值为{},", dm.getEqId() + dm.getParamId(), dm.getValue());
                dm.setUpdateTime(ConvertUtil.getNowDateTime("yyyyMMddHHmmss"));
                device.sendAllMessage(dm);
            }
        }
        return true;
    }

}