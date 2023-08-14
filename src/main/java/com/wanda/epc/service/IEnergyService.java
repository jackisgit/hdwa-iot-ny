package com.wanda.epc.service;

import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.vo.EnergyStatisticalVo;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;

import java.util.List;

/**
 * <p>
 * 能源接口
 * </p>
 *
 * @author chenxin
 * @since 2023/8/14
 */
public interface IEnergyService {

    List<TwentyFourPowerVo> queryTwentyFourPower();

    List<TemperatureControlVo> queryFloorData();

    List<TemperatureControlVo> queryTemperatureData();

    List<HourlyTemperatureVo> getHourlyTemperature(HourlyTemperatureRequest hourlyTemperatureRequest);

    EnergyStatisticalVo getEnergyStatistical();

}