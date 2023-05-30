package com.wanda.epc.mapper.tenement;

import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 能源统计mapper
 * @author: LianYanFei
 * @create: 2022-08-25 17:36
 **/
@Mapper
public interface EnergyStatisticalMapper {


    /**
     * 统计月度能耗
     * @return
     */
    Double monthStatistical(@Param("tableName") String tableName);


    /**
     * 统计日能耗
     * @return
     */
    List<TwentyFourPowerVo> dayStatistical(@Param("tableName") String tableName);

    /**
     * 统计山个月能耗
     * @return
     */
    List<TwentyFourPowerVo> lastDayStatistical(@Param("tableName") String tableName,
                                               @Param("lastMonthTableName") String lastMonthTableName);


    /**
     *
     * 统计周能耗
     * @return
     */
    Double weekStatistical(@Param("tableName") String tableName);
}
