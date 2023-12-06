package com.wanda.epc.controller;

import com.wanda.epc.common.api.Result;
import com.wanda.epc.entity.vo.EnergyStatisticalVo;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.service.IEnergyStatisticalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 能源统计web
 * @author: LianYanFei
 * @create: 2022-08-25 19:50
 **/
@RestController
@RequestMapping("/side/energy")
public class EnergyStatisticalController {

    @Autowired
    private IEnergyStatisticalService energyStatisticalService;

    @PostMapping("/statistical")
    Result<EnergyStatisticalVo> getEnergyStatistical() {
        EnergyStatisticalVo energyStatistical = energyStatisticalService.getEnergyStatistical();
        return Result.data(energyStatistical);
    }

//    @PostMapping("/weekEnergyStatistical")
//    Result<List<TwentyFourPowerVo>> getWeekEnergyStatistical() {
//        List<TwentyFourPowerVo> weekEnergyStatistical = energyStatisticalService.getWeekEnergyStatistical();
//        return Result.data(weekEnergyStatistical);
//    }

}