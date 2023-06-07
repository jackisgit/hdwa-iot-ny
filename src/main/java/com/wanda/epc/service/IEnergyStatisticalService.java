package com.wanda.epc.service;

import com.wanda.epc.entity.vo.EnergyStatisticalVo;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;

import java.math.BigDecimal;
import java.time.LocalDate;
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
     * @return
     */
    EnergyStatisticalVo getEnergyStatistical();

    /**
     * 7天能源统计
     *
     * @return
     */
    List<TwentyFourPowerVo> getWeekEnergyStatistical();

    /**
     * 日实际能耗
     *
     * @param localDate
     * @return
     */
    BigDecimal getDay(LocalDate localDate);

    /**
     * 月实际能耗
     *
     * @param year
     * @param month
     * @return
     */
    BigDecimal getMonth(int year, int month);

    /**
     * 年实际能耗
     *
     * @param year
     * @return
     */
    BigDecimal getYear(int year);

}