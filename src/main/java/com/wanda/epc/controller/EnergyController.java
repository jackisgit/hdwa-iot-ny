package com.wanda.epc.controller;

import com.wanda.epc.common.api.Result;
import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.vo.EnergyStatisticalVo;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.service.IEnergyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 能源接口
 * </p>
 *
 * @author chenxin
 * @since 2023/8/14
 */
@Api("能源接口")
@RestController
@RequestMapping("/side")
public class EnergyController {

    @Autowired
    private IEnergyService energyService;

    @ApiOperation("24小时功率")
    @PostMapping("/power/queryTwentyFourPower")
    public Result<List<TwentyFourPowerVo>> queryTwentyFourPower() {
        return Result.data(energyService.queryTwentyFourPower(null));
    }

    @ApiOperation("楼层均温")
    @PostMapping("/temperature/queryFloorData")
    public Result<List<TemperatureControlVo>> queryFloorData() {
        return Result.data(energyService.queryFloorData());
    }

    @ApiOperation("温控点位")
    @PostMapping("/temperature/queryTemperatureData")
    public Result<List<TemperatureControlVo>> queryTemperatureData() {
        return Result.data(energyService.queryTemperatureData());
    }

    @ApiOperation("楼层24小时温度")
    @PostMapping("/temperature/getHourlyTemperature")
    public List<HourlyTemperatureVo> getHourlyTemperature(@RequestBody HourlyTemperatureRequest hourlyTemperatureRequest) {
        return energyService.getHourlyTemperature(hourlyTemperatureRequest);
    }

    @ApiOperation("能耗统计")
    @PostMapping("/energy/statistical")
    public Result<EnergyStatisticalVo> getEnergyStatistical() {
        return Result.data(energyService.getEnergyStatistical());
    }

}