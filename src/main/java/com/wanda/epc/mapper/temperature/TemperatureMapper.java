package com.wanda.epc.mapper.temperature;

import com.wanda.epc.entity.original.Temperature;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author LianYanFei
 * @version 1.0
 * @project side-collect-service
 * @description 环境温度mapper
 * @date 2023/2/28 14:26:38
 */
@Repository
public interface TemperatureMapper {

    Temperature selectOne(@Param("point") String point, @Param("type") String type);

    void save(@Param("dto") Temperature dto);

    void update(@Param("dto") Temperature dto);

    List<Temperature> queryList(@Param("type") String type);

}