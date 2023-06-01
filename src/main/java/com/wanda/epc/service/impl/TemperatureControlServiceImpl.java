package com.wanda.epc.service.impl;

import cn.hutool.core.date.DateUtil;
import com.wanda.epc.common.TemperatureControlProperties;
import com.wanda.epc.entity.original.Temperature;
import com.wanda.epc.entity.dto.TemperatureControlDto;
import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.SignDataVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.mapper.original.TemperatureControlMapper;
import com.wanda.epc.service.ITemperatureControlService;
import com.wanda.epc.service.ITemperatureService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @program: side-collect-service
 * @description: 温控点位服务实现
 * @author: LianYanFei
 * @create: 2022-08-26 11:38
 **/
@Service
public class TemperatureControlServiceImpl implements ITemperatureControlService {


    @Resource
    private TemperatureControlMapper temperatureControlMapper;

    @Autowired
    private ITemperatureService iTemperatureService;

    @Resource
    private TemperatureControlProperties temperatureControlProperties;

    @Value("${epc.buildingId}")
    private String buildingId;


    @Override
    public List<TemperatureControlVo> getFloorData() {
        List<TemperatureControlVo> resultList = new ArrayList<>();
        String month = DateUtil.format(new Date(), "yyyyMM");
        String startTime = DateUtil.format(DateUtil.beginOfDay(new Date()), "yyyy-MM-dd");
        String tableName = month.concat("_monthdata_").concat(buildingId);
        for (Map.Entry<String, String> floor : temperatureControlProperties.getFloorMap().entrySet()) {
            List<String> firstList = Arrays.asList(floor.getValue().split(","));
            TemperatureControlVo temperatureControlVo = new TemperatureControlVo();
            temperatureControlVo.setFloorName(floor.getKey());
            temperatureControlVo.setDataSign(String.valueOf(queryTemperature(firstList, startTime, tableName)));
            resultList.add(temperatureControlVo);
        }
        return resultList;
    }

    @Override
    public List<TemperatureControlVo> getFloorList(String type) {
        List<Temperature> temperatures = iTemperatureService.queryList(type);
        List<TemperatureControlVo> list = new ArrayList<>();
        if (!CollectionUtils.isEmpty(temperatures)) {
            list = temperatures.stream().map(temperature -> {
                TemperatureControlVo temperatureControlVo = new TemperatureControlVo();
                int duration = temperature.getDuration();
                if (duration <= 12 && duration >= 6) {
                    temperatureControlVo.setTime(duration * 5);
                    temperatureControlVo.setColour(1);
                } else if (duration >= 12) {
                    temperatureControlVo.setTime(duration * 5);
                    temperatureControlVo.setColour(2);
                } else {
                    temperatureControlVo.setTime(0);
                    temperatureControlVo.setColour(0);
                }
                temperatureControlVo.setFloorName(temperature.getPoint());
                temperatureControlVo.setDataSign(temperature.getData() != null ? String.valueOf(temperature.getData()) : "0");
                return temperatureControlVo;
            }).collect(Collectors.toList());
        }
        return list;
    }

    @Override
    public List<TemperatureControlVo> getTemperatureData() {
        List<TemperatureControlVo> result = new ArrayList<>();
        String month = DateUtil.format(new Date(), "yyyyMM");
        String startTime = DateUtil.format(DateUtil.beginOfDay(new Date()), "yyyy-MM-dd");
        String tableName = month.concat("_monthdata_").concat(buildingId);
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).startTime(startTime).build();
        List<SignDataVo> temperatureData = temperatureControlMapper.getTemperatureData(controlDto);
        if (!CollectionUtils.isEmpty(temperatureData)) {
            temperatureData.forEach(data -> {
                String localName = temperatureControlProperties.getPointMap().get(data.getDataSign());
                if (StringUtils.isNotBlank(localName)) {
                    TemperatureControlVo vo = new TemperatureControlVo();
                    vo.setLocation(localName);
                    vo.setDataSign(String.valueOf(data.getData()));
                    result.add(vo);
                }
            });
        }
        return result;
    }

    @Override
    public List<TemperatureControlVo> getTemperatureList(String type) {
        List<TemperatureControlVo> list = new ArrayList<>();
        List<Temperature> temperatures = iTemperatureService.queryList(type);
        if (!CollectionUtils.isEmpty(temperatures)) {
            temperatures.forEach(temperature -> {
                TemperatureControlVo temperatureControlVo = new TemperatureControlVo();
                int duration = temperature.getDuration();
                if (duration <= 12 && duration >= 6) {
                    temperatureControlVo.setTime(duration * 5);
                    temperatureControlVo.setColour(1);
                } else if (duration >= 12) {
                    temperatureControlVo.setTime(duration * 5);
                    temperatureControlVo.setColour(1);
                } else {
                    temperatureControlVo.setTime(0);
                    temperatureControlVo.setColour(0);
                }
                temperatureControlVo.setLocation(temperature.getPoint());
                temperatureControlVo.setDataSign(temperature.getData() != null ? String.valueOf(temperature.getData()) : "0");
                list.add(temperatureControlVo);
            });
        }
        return list;
    }

    @Override
    public List<HourlyTemperatureVo> getHourlyTemperature(HourlyTemperatureRequest hourlyTemperatureRequest) {
        String sign = temperatureControlProperties.getFloorMap().get(hourlyTemperatureRequest.getFloor());
        if (StringUtils.isBlank(sign)) {
            return new ArrayList<>();
        }
        String month = DateUtil.format(new Date(), "yyyyMM");
        String startTime = DateUtil.format(DateUtil.beginOfDay(new Date()), "yyyy-MM-dd");
        String tableName = month.concat("_monthdata_").concat(buildingId);
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).startTime(startTime).build();
        List<String> signList = Arrays.asList(sign.split(","));
        return temperatureControlMapper.getHourlyTemperature(controlDto, signList);
    }

    private Double queryTemperature(List<String> list, String time, String tableName) {
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).startTime(time).build();
        return temperatureControlMapper.getData(controlDto, list);
    }

}