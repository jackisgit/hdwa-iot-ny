package com.wanda.epc.mapper.original;

import com.wanda.epc.entity.dto.TemperatureControlDto;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.SignDataVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 温控点位mapper
 * @author: LianYanFei
 * @create: 2022-08-26 11:39
 **/
@Repository
public interface TemperatureControlMapper {

    Double getData(@Param("dto") TemperatureControlDto temperatureControlDto, @Param("list") List list);

    List<SignDataVo> getTemperatureData(@Param("dto") TemperatureControlDto temperatureControlDto, @Param("list") List list);

    List<HourlyTemperatureVo> getHourlyTemperature(@Param("dto") TemperatureControlDto temperatureControlDt, @Param("list") List list);

    String getLastReceivetime(@Param("tableName") String tableName, @Param("list") List list);

}