package com.wanda.epc.service.impl;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.service.ITemperatureControlService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @program: side-collect-service
 * @description: 温控点位服务实现
 * @author: LianYanFei
 * @create: 2022-08-26 11:38
 **/
@Slf4j
@Service
public class TemperatureControlServiceImpl implements ITemperatureControlService {
    @Value("${floorAndMainStoreTemperatureUrl}")
    private String floorAndMainStoreTemperatureUrl;
    @Value("${pointTemperatureUrl}")
    private String pointTemperatureUrl;
    @Value("${floorOrMainStoreTemperatureChartUrl}")
    private String floorOrMainStoreTemperatureChartUrl;
    @Value("${epc.buildingId}")
    private String buildingId;

    public static final Map<String, String> floorNameIdMap = new HashMap<>();


//    @Override
//    public List<TemperatureControlVo> getFloorData() {
//        List<TemperatureControlVo> resultList = new ArrayList<>();
//        String month = DateUtil.format(new Date(), "yyyyMM");
//        String tableName = month.concat("_monthdata_").concat(buildingId);
//        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).build();
//        for (Map.Entry<String, String> floor : temperatureControlProperties.getFloorMap().entrySet()) {
//            TemperatureControlVo temperatureControlVo = new TemperatureControlVo();
//            temperatureControlVo.setFloorName(floor.getKey());
//            List<String> signList = Arrays.asList(floor.getValue().split(","));
//            temperatureControlVo.setDataSign(temperatureControlMapper.getData(controlDto, signList));
//            resultList.add(temperatureControlVo);
//        }
//        return resultList;
//    }

    @Override
    public List<TemperatureControlVo> getFloorList() {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("projectId", buildingId);
        String result = HttpRequest.post(floorAndMainStoreTemperatureUrl)
                .form(paramMap).execute().body();
        return JSON.parseArray(result, TemperatureControlVo.class);
    }

    @Override
    public List<TemperatureControlVo> getTemperatureList() {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("projectId", buildingId);
        String result = HttpRequest.post(pointTemperatureUrl)
                .form(paramMap).execute().body();
        List<TemperatureControlVo> voList = JSON.parseArray(result, TemperatureControlVo.class);
        // 全局 map里添加温控名称与 id 的映射关系
        if (floorNameIdMap.isEmpty()) {
            voList.forEach(vo -> {
                floorNameIdMap.put(vo.getFloorName(), vo.getLocation());
            });
        }
        return voList;
    }

    @Override
    public List<HourlyTemperatureVo> getHourlyTemperature(HourlyTemperatureRequest hourlyTemperatureRequest) {
        String floorName = hourlyTemperatureRequest.getFloor();
        String floorId = floorNameIdMap.get(floorName);
        if (StringUtils.isBlank(floorId)) {
            return new ArrayList<>();
        }
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("projectId", buildingId);
        paramMap.put("floorId", floorId);
        String result = HttpRequest.post(floorOrMainStoreTemperatureChartUrl)
                .form(paramMap).execute().body();
        return JSON.parseArray(result, HourlyTemperatureVo.class);

    }

}