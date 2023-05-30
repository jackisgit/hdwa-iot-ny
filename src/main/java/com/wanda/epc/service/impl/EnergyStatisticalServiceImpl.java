package com.wanda.epc.service.impl;


import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.wanda.epc.common.constant.SideConstant;
import com.wanda.epc.constant.CollectConstant;
import com.wanda.epc.entity.dto.RatedData;
import com.wanda.epc.entity.request.EnergyStatisticalRequest;
import com.wanda.epc.entity.vo.EnergyStatisticalVo;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.mapper.tenement.EnergyStatisticalMapper;
import com.wanda.epc.service.IEnergyStatisticalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @program: side-collect-service
 * @description: 能源统计服务实现
 * @author: LianYanFei
 * @create: 2022-08-25 17:35
 **/
@Slf4j
@Service
class EnergyStatisticalServiceImpl implements IEnergyStatisticalService {

    @Resource
    private EnergyStatisticalMapper energyStatisticalMapper;


    @Value("${queryRatedDataUrl}")
    private String queryRatedDataUrl;

    @Value("${queryMonthSumRatedDataUrl}")
    private String queryMonthSumRatedDataUrl;

    @Value("${queryYearSumRatedDataUrl}")
    private String queryYearSumRatedDataUrl;

    @Value("${queryDaySumRatedDataUrl}")
    private String queryDaySumRatedDataUrl;

    @Override
    public EnergyStatisticalVo getEnergyStatistical(EnergyStatisticalRequest request) {
        String queryTime = DateUtil.format(new Date(), "yyyyMM");
        String queryDayTime = DateUtil.format(new Date(), "yyyyMMdd");
        String tableName = queryTime.concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME).concat("_")
                .concat(SideConstant.BUILDING_ID).concat("_e1_t2");
        //天额定值
        Map<String, Object> ratedDataParamMap = new HashMap<>();
        ratedDataParamMap.put("projectId", "Pj3304020130");
        ratedDataParamMap.put("queryTime", queryTime);
        String body1 = HttpRequest.get(queryRatedDataUrl).header("Authorization", "9be2851574aee0e310b093bff0e115188a3d020255fa57866cd0b8ca2eca140b.DS865SDFGVX5GN8GE8RDV2B4XB5D8B5").form(ratedDataParamMap).execute().body();
        List<RatedData> ratedData = JSON.parseArray(body1, RatedData.class);

        Map<String, Double> rateMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(ratedData)) {
            rateMap = ratedData.stream().collect(Collectors.toMap(RatedData::getTime, RatedData::getRatedValue));
        }


        //月额定值
        Map<String, Object> monthSumRatedDataParamMap = new HashMap<>();
        monthSumRatedDataParamMap.put("projectId", "Pj3304020130");
        monthSumRatedDataParamMap.put("queryTime", queryTime);
        String monthSumRatedDataResult = HttpRequest.get(queryMonthSumRatedDataUrl).header("Authorization", "9be2851574aee0e310b093bff0e115188a3d020255fa57866cd0b8ca2eca140b.DS865SDFGVX5GN8GE8RDV2B4XB5D8B5").form(monthSumRatedDataParamMap).execute().body();
        RatedData monthSumRatedData = JSON.parseObject(monthSumRatedDataResult, RatedData.class);


        Double monthSumRated = monthSumRatedData.getRatedValue();
        BigDecimal monthRated = BigDecimal.valueOf(monthSumRated);
        //年额定值
        Map<String, Object> yearSumRatedDataParamMap = new HashMap<>();
        yearSumRatedDataParamMap.put("projectId", "Pj3304020130");
        yearSumRatedDataParamMap.put("queryTime", queryTime);
        String yearSumRatedDataResult = HttpRequest.get(queryYearSumRatedDataUrl).header("Authorization", "9be2851574aee0e310b093bff0e115188a3d020255fa57866cd0b8ca2eca140b.DS865SDFGVX5GN8GE8RDV2B4XB5D8B5").form(yearSumRatedDataParamMap).execute().body();
        JSONObject yearSumRatedData = JSON.parseObject(yearSumRatedDataResult, JSONObject.class);
        String yearValue = String.valueOf(yearSumRatedData.get("ratedValue"));
//        Double yearSumRated = 9754210.9;//yearSumRatedData.getRatedValue();
        //今日定额
        Map<String, Object> daySumRatedDataParamMap = new HashMap<>();
        daySumRatedDataParamMap.put("projectId", "Pj3304020130");
        daySumRatedDataParamMap.put("queryTime", queryDayTime);
        String daySumRatedDataResult = HttpRequest.get(queryDaySumRatedDataUrl).header("Authorization", "9be2851574aee0e310b093bff0e115188a3d020255fa57866cd0b8ca2eca140b.DS865SDFGVX5GN8GE8RDV2B4XB5D8B5").form(daySumRatedDataParamMap).execute().body();
        RatedData daySumRatedData = JSON.parseObject(daySumRatedDataResult, RatedData.class);


        Double daySumRated = daySumRatedData.getRatedValue();
        //1.查询整个月每天能耗实际数据
        List<TwentyFourPowerVo> actualUsageList = energyStatisticalMapper.dayStatistical(tableName);
        if (!CollectionUtils.isEmpty(actualUsageList)) {
            for (TwentyFourPowerVo twentyFourPowerVo : actualUsageList) {
                String format = DateUtil.format(twentyFourPowerVo.getTimeFrom(), "yyyyMMddHHmmss");
                log.info("时间：{} 取出的数据为：{}", format, rateMap.get(format));
                twentyFourPowerVo.setRatedValue(rateMap.get(format));
            }
        }
        log.info("每天能耗实际数据结果集：{}", JSON.toJSONString(actualUsageList));
        //2.算出月能耗预算使用率
        Double monthStatistical = energyStatisticalMapper.monthStatistical(tableName);
        BigDecimal monthUsage = BigDecimal.valueOf(monthStatistical).divide(monthRated, RoundingMode.UP);
        log.info("月能耗预算使用率结果集：{}", monthUsage);
        //3.算出日能耗预算使用率
        Double day = new Double(0);
        BigDecimal dayUsage = new BigDecimal(0);
        BigDecimal daySum = BigDecimal.valueOf(daySumRated);
        if (!CollectionUtils.isEmpty(actualUsageList)) {
            //获取最后一条为今天
            TwentyFourPowerVo twentyFourPowerVo = actualUsageList.get(actualUsageList.size() - 1);
            day = twentyFourPowerVo.getPowerValue();
            dayUsage = BigDecimal.valueOf(day).divide(daySum, RoundingMode.UP);
            log.info("日能耗预算使用率结果集：{}", dayUsage);
        }
        //4.算出年能耗预算使用率
        Double yearCount = new Double(0);
        Double lastYearCount = new Double(0);
        Date nyDate = DateUtil.parse(queryTime);
        //现在时间
        Calendar calendarNow = Calendar.getInstance();
        Calendar calendar = Calendar.getInstance();
        //开始统计时间
        calendar.setTime(nyDate);
        for (int i = 0; i <= calendarNow.get(Calendar.MONTH); i++) {
            yearCount = yearCount + getMonth(calendarNow.get(Calendar.YEAR), i + 1, SideConstant.BUILDING_ID);
        }
        //5.算出去年能耗总数
        for (int i = 0; i <= 12; i++) {
            lastYearCount = lastYearCount + getMonth(calendarNow.get(Calendar.YEAR) - 1, i + 1, SideConstant.BUILDING_ID);
        }
        BigDecimal yearRated = BigDecimal.valueOf(Double.valueOf(yearValue));
        BigDecimal yearUsage = BigDecimal.valueOf(yearCount).divide(yearRated, RoundingMode.UP);
        log.info("年能耗预算使用率结果集：{}", yearUsage);
        //6.算出周能耗
        Double week = energyStatisticalMapper.weekStatistical(tableName);
        EnergyStatisticalVo statisticalVo = EnergyStatisticalVo.builder().actualUsageList(actualUsageList)
                .dayUsage(dayUsage).monthUsage(monthUsage).yearUsage(yearUsage).day(day).week(week).month(monthStatistical).year(yearCount).lastYear(lastYearCount)
                .day(day).week(week).month(monthStatistical).year(yearCount).lastYear(lastYearCount)
                .dayQuota(daySumRated).monthQuota(monthRated.doubleValue()).yearQuota(Double.valueOf(yearValue))
                .build();
        return statisticalVo;
    }

    @Override
    public List<TwentyFourPowerVo> getWeekEnergyStatistical(EnergyStatisticalRequest request) {
        String queryTime = DateUtil.format(new Date(), "yyyyMM");
        String tableName = queryTime.concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME).concat("_")
                .concat(SideConstant.BUILDING_ID).concat("_e1_t2");
        //前7天额定值
        //如果前7天有上个月数据，需要两张表合并查询
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(new Date());
        calendar.add(Calendar.MONTH, -1);
        String lastMonthQueryTime = DateUtil.format(calendar.getTime(), "yyyyMM");
        String lastMonthTableName = lastMonthQueryTime.concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME)
                .concat("_")
                .concat(SideConstant.BUILDING_ID).concat("_e1_t2");
        List<TwentyFourPowerVo> lastActualUsageList = energyStatisticalMapper.lastDayStatistical(tableName, lastMonthTableName);
        return lastActualUsageList;
    }


    /**
     * 获取每月的能耗实际数据
     *
     * @param year
     * @param month
     * @return
     */
    private Double getMonth(int year, int month, String buildingId) {
        Double monthStatistical = Double.valueOf(0);
        try {
            // 获取当前时间
            Calendar c = Calendar.getInstance();
            // 本日时间
            c.set(Calendar.YEAR, year);
            c.set(Calendar.MONTH, month - 1);
            String tableName = DateUtil.format(c.getTime(), "yyyyMM").concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME).concat("_")
                    .concat(buildingId).concat("_e1_t2");
            monthStatistical = energyStatisticalMapper.monthStatistical(tableName);
            return monthStatistical;
        } catch (Exception e) {
            log.info("======》{}", e.getMessage());

        } finally {
            return monthStatistical;
        }
    }

}