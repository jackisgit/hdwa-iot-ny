package com.wanda.epc.service;

import com.wanda.epc.entity.request.EnergyStatisticalRequest;
import com.wanda.epc.entity.vo.EnergyStatisticalVo;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;

import java.util.List;


/**
 * @program: side-collect-service
 * @description: 子系统概览-能源统计服务
 * @author: LianYanFei
 * @create: 2022-08-25 17:31
 **/
public interface IEnergyStatisticalService {

    /**
     * 能源统计
     *
     * @param request
     * @return
     */
    EnergyStatisticalVo getEnergyStatistical(EnergyStatisticalRequest request);

    /**
     * 7天能源统计
     *
     * @param request
     * @return
     */
    List<TwentyFourPowerVo> getWeekEnergyStatistical(EnergyStatisticalRequest request);

}