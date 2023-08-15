package com.wanda.epc.mapper.energy;

import com.wanda.epc.entity.energy.EnergyTemperature;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 能源接口
 * </p>
 *
 * @author chenxin
 * @since 2023/8/14
 */
@Mapper
public interface EnergyTemperatureMapper {

    List<EnergyTemperature> selectList(@Param("floor") String floor, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    void batchInsert(List<EnergyTemperature> energyTemperatures);

}