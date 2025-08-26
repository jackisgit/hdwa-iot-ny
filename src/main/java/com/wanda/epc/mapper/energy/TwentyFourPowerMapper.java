package com.wanda.epc.mapper.energy;

import com.wanda.epc.entity.dto.TwentyFourPowerVoDto;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 24小时功率监测
 * @author: LianYanFei
 * @create: 2022-08-25 14:23
 **/
@Mapper
public interface TwentyFourPowerMapper {


    /**
     * 查询24小时功率
     *
     * @param twentyFourPowerVoDto
     * @return
     */
    List<TwentyFourPowerVo> getTwentyFourPower(@Param("dto") TwentyFourPowerVoDto twentyFourPowerVoDto);


    List<TwentyFourPowerVo> getTwentyFourPowerNew(@Param("tableName") String tableName, @Param("tableColumn") String tableColumn, @Param("startTime") String startTime, @Param("endTime") String endTime);
}