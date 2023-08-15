package com.wanda.epc.mapper.energy;

import com.wanda.epc.entity.energy.EnergyPower;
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
public interface EnergyPowerMapper {

    List<EnergyPower> selectList(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    void batchInsert(List<EnergyPower> energyPowers);

}