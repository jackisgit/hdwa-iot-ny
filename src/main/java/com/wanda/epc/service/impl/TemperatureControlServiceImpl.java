package com.wanda.epc.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.wanda.epc.common.RedisUtil;
import com.wanda.epc.common.TemperatureControlProperties;
import com.wanda.epc.entity.dto.RatedData;
import com.wanda.epc.entity.dto.TemperatureControlDto;
import com.wanda.epc.entity.original.Temperature;
import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.SignDataVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.mapper.original.TemperatureControlMapper;
import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.service.ITemperatureControlService;
import com.wanda.epc.service.ITemperatureService;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@Service
public class TemperatureControlServiceImpl implements ITemperatureControlService {

    @Autowired
    RedisUtil redisUtil;

    @Resource
    private TemperatureControlMapper temperatureControlMapper;

    @Autowired
    private ITemperatureService iTemperatureService;

    @Resource
    private TemperatureControlProperties temperatureControlProperties;

    @Value("${epc.buildingId}")
    private String buildingId;

    @Value("${queryFloorData}")
    private String queryFloorData;

    @Value("${getHourlyTemperature}")
    private String getHourlyTemperature;

    @Value("${authorization}")
    private String authorization;


    @Override
    public List<TemperatureControlVo> getFloorData() {
        List<TemperatureControlVo> resultList = new ArrayList<>();
        String month = DateUtil.format(new Date(), "yyyyMM");
        String tableName = month.concat("_monthdata_").concat(buildingId);
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).build();
        for (Map.Entry<String, String> floor : temperatureControlProperties.getFloorMap().entrySet()) {
            TemperatureControlVo temperatureControlVo = new TemperatureControlVo();
            temperatureControlVo.setFloorName(floor.getKey());
            List<String> signList = Arrays.asList(floor.getValue().split(","));
            temperatureControlVo.setDataSign(temperatureControlMapper.getData(controlDto, signList));
            resultList.add(temperatureControlVo);
        }
        return resultList;
    }

    @Override
    public List<TemperatureControlVo> getFloorList(String projectId) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("projectId", projectId);
        String body = HttpRequest.get(queryFloorData).header("Authorization", authorization).form(paramMap).execute().body();
        List<TemperatureControlVo> temperatureData = JSON.parseArray(body, TemperatureControlVo.class);
        return temperatureData;
    }

    @Override
    public List<TemperatureControlVo> getTemperatureData() {
        List<TemperatureControlVo> result = new ArrayList<>();
        String month = DateUtil.format(new Date(), "yyyyMM");
        String tableName = month.concat("_monthdata_").concat(buildingId);
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).build();
        List<String> list = new ArrayList<>(temperatureControlProperties.getPointMap().keySet());
        List<SignDataVo> temperatureDataList = temperatureControlMapper.getTemperatureData(controlDto, list);
        for (String sign : list) {
            SignDataVo signDataVo = temperatureDataList.stream().filter((data) -> Objects.equals(sign, data.getDataSign())).findAny().orElse(null);
            String localName = temperatureControlProperties.getPointMap().get(sign);
            if (Objects.nonNull(signDataVo)) {
                TemperatureControlVo vo = new TemperatureControlVo();
                vo.setLocation(localName);
                vo.setDataSign(signDataVo.getData());
                result.add(vo);
            } else {
                log.error("温控点位无数据，请检查数据库数据. tableName: {}, sign: {}, localName: {}", tableName, sign, localName);
            }
        }
        return result;
    }

    @Override
    public List<TemperatureControlVo> getTemperatureList() {
        List<TemperatureControlVo> list = new ArrayList<>();
        Map<String, String> pointMap = temperatureControlProperties.getPointMap();
        for (String key :pointMap.keySet()){
            DeviceMessage dm = JSON.parseObject(JSON.toJSONString(redisUtil.get(key)), DeviceMessage.class);
            String value = dm.getValue();
            if (dm !=null && StringUtils.isNotEmpty(value) && !value.equals("0") && !value.equals("0.0")){
                TemperatureControlVo temperature = new TemperatureControlVo();
                temperature.setColour(1);
                temperature.setLocation(pointMap.get(key));
                temperature.setDataSign(Double.valueOf(value));
                list.add(temperature);
            }
        }
        return list;
    }

    @Override
    public List<HourlyTemperatureVo> getHourlyTemperature(HourlyTemperatureRequest hourlyTemperatureRequest) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("projectId", hourlyTemperatureRequest.getProjectId());
        paramMap.put("floorId", hourlyTemperatureRequest.getFloorId());
        String body = HttpRequest.get(getHourlyTemperature).header("Authorization", authorization).form(paramMap).execute().body();
        List<HourlyTemperatureVo> hourlyTemperature = JSON.parseArray(body, HourlyTemperatureVo.class);
        hourlyTemperature = hourlyTemperature.stream()
                .map(temp -> {
                    temp.setSignData(Math.round(temp.getSignData() * 100.0) / 100.0);
                    return temp;
                })
                .collect(Collectors.toList());
        return hourlyTemperature;
    }

    private Double queryTemperature(String tableName, List<String> signList) {
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).build();
        return temperatureControlMapper.getData(controlDto, signList);
    }

}