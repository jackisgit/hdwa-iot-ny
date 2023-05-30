package com.wanda.epc.mapper.tenement;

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

}