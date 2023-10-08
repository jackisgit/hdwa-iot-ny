package com.wanda.epc.service.impl;

import com.wanda.epc.entity.original.Temperature;
import com.wanda.epc.mapper.temperature.TemperatureMapper;
import com.wanda.epc.service.ITemperatureService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author LianYanFei
 * @version 1.0
 * @project side-collect-service
 * @description 环境温度服务实现
 * @date 2023/2/28 14:25:06
 */
@Service
public class TemperatureServiceImpl implements ITemperatureService {

    @Resource
    private TemperatureMapper temperatureMapper;

    @Override
    public Temperature getTemperatureByFloor(String floor, String type) {
        return temperatureMapper.selectOne(floor, type);
    }

    @Override
    public void save(Temperature temperature) {
        temperatureMapper.save(temperature);
    }

    @Override
    public void update(Temperature temperature) {
        temperatureMapper.update(temperature);
    }

    @Override
    public List<Temperature> queryList(String type) {
        return temperatureMapper.queryList(type);
    }

}