package com.wanda.epc.service;

import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.vo.EnergyStatisticalVo;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 能源接口
 * </p>
 *
 * @author chenxin
 * @since 2023/8/14
 */
public interface IEnergyService {

    List<TwentyFourPowerVo> queryTwentyFourPower(LocalDate nowDate);

    List<TemperatureControlVo> queryFloorData();

    List<TemperatureControlVo> queryTemperatureData();

    List<HourlyTemperatureVo> getHourlyTemperature(HourlyTemperatureRequest hourlyTemperatureRequest);

    EnergyStatisticalVo getEnergyStatistical();

    Map<String, BigDecimal> getPowerMap(LocalDateTime nowDateTime);

    void syncPower(LocalDateTime nowDateTime);

    void syncFloorTemperature();

}