package com.wanda.epc.mapper.energy;

import com.wanda.epc.entity.TB_SAMPLE5MIN_EXT;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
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
     * 统计日实际能耗
     *
     * @return
     */
    BigDecimal getDay(@Param("tableName") String tableName, @Param("timefrom") String timefrom);

    /**
     * 统计月实际能耗
     *
     * @return
     */
    BigDecimal getMonth(@Param("tableName") String tableName);

    /**
     * 统计周实际能耗
     *
     * @return
     */
    BigDecimal getWeek(@Param("tableName") String tableName);

    /**
     * 查询当月每日实际能耗
     *
     * @return
     */
    List<TwentyFourPowerVo> dayStatistical(@Param("tableName") String tableName);

    /**
     * 统计山个月能耗
     *
     * @return
     */
    List<TwentyFourPowerVo> lastDayStatistical(@Param("tableName") String tableName,
                                               @Param("lastMonthTableName") String lastMonthTableName);

    /**
     * 查询表名
     *
     * @return
     */
    TB_SAMPLE5MIN_EXT selectTableName(@Param("tableNo") Integer tableNo, @Param("recordNo") Integer recordNo);

    /**
     * 查询当月每日数据
     *
     * @return
     */
    List<TwentyFourPowerVo> queryDayDataList(@Param("tableName") String tableName, @Param("tableColumn") String tableColumn, @Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询数据
     *
     * @return
     */
    TwentyFourPowerVo queryData(@Param("tableName") String tableName, @Param("tableColumn") String tableColumn);


    /**
     * 查询数据
     *
     * @return
     */
    List<TwentyFourPowerVo> queryHourlyTemperatureList(@Param("tableName") String tableName, @Param("tableColumn") String tableColumn, @Param("startTime") String startTime, @Param("endTime") String endTime);

}