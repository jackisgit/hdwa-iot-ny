package com.wanda.epc.controller;

import com.wanda.epc.common.api.Result;
import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.request.TemperatureControlRequest;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.service.ITemperatureControlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 子系统概览-温度点控web
 * @author: LianYanFei
 * @create: 2022-08-26 13:50
 **/
@RestController
@RequestMapping("/side/temperature")
public class TemperatureControlController {

    @Autowired
    private ITemperatureControlService temperatureControlService;


    /**
     * @description 查询楼层温度
     * @author LianYanFei
     * @date 2023/2/19
     */
    @PostMapping("/queryFloorData")
    Result<List<TemperatureControlVo>> queryFloorData(@RequestBody TemperatureControlRequest temperatureControlRequest) {
        List<TemperatureControlVo> temperatureData = temperatureControlService.getFloorList(temperatureControlRequest.getProjectId());
        return Result.data(temperatureData);
    }


    /**
     * @description 查询温控点位
     * @author LianYanFei
     * @date 2023/2/19
     */
    @PostMapping("/queryTemperatureData")
    Result<List<TemperatureControlVo>> getTemperatureData(@RequestBody TemperatureControlRequest temperatureControlRequest) {
        List<TemperatureControlVo> temperatureData = temperatureControlService.getTemperatureList();
        return Result.data(temperatureData);
    }

    /**
     * @description 查询楼层24小时温度
     * @author LianYanFei
     * @date 2023/2/19
     */
    @PostMapping("/getHourlyTemperature")
    public List<HourlyTemperatureVo> getHourlyTemperature(@RequestBody HourlyTemperatureRequest hourlyTemperatureRequest) {
        List<HourlyTemperatureVo> hourlyTemperature = temperatureControlService.getHourlyTemperature(hourlyTemperatureRequest);
        return hourlyTemperature;
    }
}