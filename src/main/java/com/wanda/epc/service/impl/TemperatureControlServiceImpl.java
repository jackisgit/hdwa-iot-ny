package com.wanda.epc.service.impl;

import cn.hutool.core.date.DateUtil;
import com.wanda.epc.common.constant.SideConstant;
import com.wanda.epc.constant.CollectConstant;
import com.wanda.epc.entity.Temperature;
import com.wanda.epc.entity.dto.TemperatureControlDto;
import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.SignDataVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.mapper.original.TemperatureControlMapper;
import com.wanda.epc.service.ITemperatureControlService;
import com.wanda.epc.service.ITemperatureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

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


    /**
     * @description 一层对应温感点位
     * @author LianYanFei
     * @date 2023/2/19
     */
    private static final Map<String, String> floorMap = new TreeMap<>();

    static {
        floorMap.put("1F", "6000,6001,6002,6003,6004,6012,6013,6014");
        floorMap.put("2F", "6015,6016,6018,6019,6021,6022,6023");
        floorMap.put("3F", "6008,6009,6024,6025");
        floorMap.put("4F", "6005,6006,6007,6010,6011,6017,6020");
    }


    private static final Map<String, String> map = new LinkedHashMap<String, String>();

    static {
        map.put("6000", "优衣库店铺内");
        map.put("6001", "BOBOBO店铺内");
        map.put("6002", "优衣库店铺外");
        map.put("6003", "1063杰克琼斯店铺外");
        map.put("6004", "1058小米之家店铺外");
        map.put("6005", "影城内主通道");
        map.put("6006", "影城IMAX厅外");
        map.put("6007", "4028汉拿山店铺外");
        map.put("6008", "百货3层内");
        map.put("6009", "3029B热风店铺外");
        map.put("6010", "4013千叶店铺外");
        map.put("6011", "4018石锅印象门口");
        map.put("6012", "百货1层内");
        map.put("6013", "1027萱子店铺外");
        map.put("6014", "1019eifini店铺外");
        map.put("6015", "百货2层内");
        map.put("6016", "2028雅柔店铺外");
        map.put("6017", "4009六千海里店铺外");
        map.put("6018", "2015阿吉豆店铺外");
        map.put("6019", "3015青柠蜜店铺外");
        map.put("6020", "4005宽巷子店铺外");
        map.put("6021", "宝贝王店铺内");
        map.put("6022", "三福店铺外");
        map.put("6023", "三福店铺内");
        map.put("6024", "大玩家店铺内");
        map.put("6025", "3002悦四海店铺外");
    }


    @Override
    public List<TemperatureControlVo> getFloorData() {
        List<TemperatureControlVo> resultList = new ArrayList<>();
        String now = DateUtil.format(new Date(), "yyyyMM");
        String startTime = DateUtil.format(DateUtil.beginOfDay(new Date()), "yyyy-MM-dd");
        String tableName = now.concat("_").concat("monthdata").concat("_").concat(SideConstant.BUILDING_ID);
        for (Map.Entry<String, String> floor : floorMap.entrySet()) {
            List<String> firstList = Arrays.asList(floor.getValue());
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
        String now = DateUtil.format(new Date(), "yyyyMM");
        String startTime = DateUtil.format(DateUtil.beginOfDay(new Date()), "yyyy-MM-dd");
        String tableName = now.concat("_").concat("monthdata").concat("_").concat(SideConstant.BUILDING_ID);
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).startTime(startTime).build();
        List<SignDataVo> temperatureData = temperatureControlMapper.getTemperatureData(controlDto);
        if (!CollectionUtils.isEmpty(temperatureData)) {
            temperatureData.forEach(data -> {
                String localName = map.get(data.getDataSign());
                if (!StringUtils.isEmpty(localName)) {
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
        String now = DateUtil.format(new Date(), "yyyyMM");
        String startTime = DateUtil.format(DateUtil.beginOfDay(new Date()), "yyyy-MM-dd");
        String tableName = now.concat("_").concat("monthdata").concat("_").concat(SideConstant.BUILDING_ID);
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).startTime(startTime).build();
        List<String> signList = Arrays.asList(floorMap.get(hourlyTemperatureRequest.getFloor()));
        List<HourlyTemperatureVo> hourlyTemperature = temperatureControlMapper.getHourlyTemperature(controlDto, signList);
        return hourlyTemperature;
    }

    private Double queryTemperature(List<String> list, String time, String tableName) {
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).startTime(time).build();
        Double data = temperatureControlMapper.getData(controlDto, list);
        return data;
    }

}