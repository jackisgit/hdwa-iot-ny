package com.wanda.epc.device;

import cn.hutool.core.lang.UUID;
import cn.hutool.json.JSONUtil;
import com.wanda.epc.entity.original.Temperature;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.service.ITemperatureControlService;
import com.wanda.epc.service.ITemperatureService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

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
    private ITemperatureControlService iTemperatureControlService;

    @Autowired
    private ITemperatureService iTemperatureService;

    /**
     * 环境温度数据同步
     *
     * @throws Exception
     */
    public void processData() throws Exception {
        log.info("=====================开始进行环境温度数据采集=====================");
        // 楼层温度
        List<TemperatureControlVo> floorData = iTemperatureControlService.getFloorData();
        if (!CollectionUtils.isEmpty(floorData)) {
            saveOrUpdateList(floorData, "0");
        }
        log.info("楼层温度同步完成");
        // 温控点位
        List<TemperatureControlVo> temperatureData = iTemperatureControlService.getTemperatureData();
        if (!CollectionUtils.isEmpty(temperatureData)) {
            saveOrUpdateList(temperatureData, "1");
        }
        log.info("温控点位同步完成");
        log.info("=====================环境温度数据采集完成=====================");
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateList(List<TemperatureControlVo> list, String type) {
        for (TemperatureControlVo vo : list) {
            if (Objects.isNull(vo.getDataSign())) {
                log.error("温控点位无数据，请检查数据库数据. temperature: {}", JSONUtil.toJsonStr(vo));
                continue;
            }
            String floorName = StringUtils.isNotBlank(vo.getFloorName()) ? vo.getFloorName() : vo.getLocation();
            int duration = 0;
            Temperature temperatureFloor = iTemperatureService.getTemperatureByFloor(floorName, type);
            Double signOne = Double.valueOf("26.00");
            Double signTwo = Double.valueOf("27.00");
            if (Objects.nonNull(temperatureFloor)) {
                if (vo.getDataSign() < signOne || vo.getDataSign() > signTwo) {
                    duration = temperatureFloor.getDuration() + 1;
                }
                temperatureFloor.setDuration(duration);
                temperatureFloor.setData(vo.getDataSign());
                temperatureFloor.setUpdateTime(vo.getReceivetime());
                iTemperatureService.update(temperatureFloor);
            } else {
                if (vo.getDataSign() < signOne || vo.getDataSign() > signTwo) {
                    duration = 1;
                }
                Temperature temperature = Temperature.builder().id(UUID.fastUUID().toString())
                        .point(floorName).time("0").data(vo.getDataSign())
                        .creatTime(new Date()).updateTime(new Date()).type(type)
                        .duration(duration).build();
                iTemperatureService.save(temperature);
            }
        }
    }

}