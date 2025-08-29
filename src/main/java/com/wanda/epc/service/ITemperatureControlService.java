package com.wanda.epc.service;

import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 温控点位服务
 * @author: LianYanFei
 * @create: 2022-08-26 11:37
 **/
public interface ITemperatureControlService {

    List<TemperatureControlVo> getFloorData();

    List<TemperatureControlVo> getFloorList(String type);

    List<TemperatureControlVo> getTemperatureData();

    List<TemperatureControlVo> getTemperatureList(String type);

    List<HourlyTemperatureVo> getHourlyTemperature(HourlyTemperatureRequest hourlyTemperatureRequest);


    List<TemperatureControlVo> getFloorDataNew();

    List<TemperatureControlVo> getTemperatureDataNew();

    List<HourlyTemperatureVo> getHourlyTemperatureNew(HourlyTemperatureRequest hourlyTemperatureRequest);


}