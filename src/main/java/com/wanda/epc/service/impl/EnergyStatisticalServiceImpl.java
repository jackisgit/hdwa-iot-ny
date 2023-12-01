package com.wanda.epc.service.impl;


import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.wanda.epc.common.constant.SideConstant;
import com.wanda.epc.entity.dto.RatedData;
import com.wanda.epc.entity.vo.EnergyStatisticalVo;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.mapper.energy.EnergyStatisticalMapper;
import com.wanda.epc.service.IEnergyStatisticalService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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

    @Value("${wd.projectId}")
    private String projectId;

    @Value("${epc.buildingId}")
    private String buildingId;

    @Value("${authorization}")
    private String authorization;

    @Override
    public EnergyStatisticalVo getEnergyStatistical() {
        String queryTime = DateUtil.format(new Date(), "yyyyMM");
        String tableName = queryTime.concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME).concat("_")
                .concat(buildingId).concat("_e1_t2");
        LocalDateTime nowDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0));
        /*DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String format = nowDateTime.format(formatter);*/
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 当月每日能耗定额
        Map<String, Object> ratedDataParamMap = new HashMap<>();
        ratedDataParamMap.put("projectId", projectId);
        ratedDataParamMap.put("queryTime", queryTime);
        String body1 = HttpRequest.get(queryRatedDataUrl).header("Authorization", authorization).form(ratedDataParamMap).execute().body();
        List<RatedData> ratedData = JSON.parseArray(body1, RatedData.class);
        // 判断是否已导入能耗定额
        if (CollectionUtils.isEmpty(ratedData)) {
            BigDecimal defaultValue = new BigDecimal(0);
            return EnergyStatisticalVo.builder().actualUsageList(new ArrayList<>())
                    .dayUsage(defaultValue).monthUsage(defaultValue).yearUsage(defaultValue)
                    .day(defaultValue).month(defaultValue).year(defaultValue).lastYear(defaultValue)
                    .dayQuota(defaultValue).monthQuota(defaultValue).yearQuota(defaultValue)
                    .build();
        }
        ratedData.removeIf(d -> StringUtils.isBlank(d.getTime()) || Objects.isNull(d.getRatedValue()));
        Map<String, BigDecimal> rateMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(ratedData)) {
            rateMap = ratedData.stream().collect(Collectors.toMap(RatedData::getTime, RatedData::getRatedValue, (key1, key2) -> key1));
        }
        // 日能耗定额
        String format1 = dtf.format(nowDateTime);
        BigDecimal dayQuota = Objects.isNull(rateMap.get(dtf.format(nowDateTime))) ? new BigDecimal(0) : rateMap.get(dtf.format(nowDateTime));
        // 月能耗定额
        BigDecimal monthQuota = new BigDecimal(0);
        for (RatedData data : ratedData) {
            monthQuota = monthQuota.add(data.getRatedValue());
        }
        // 年能耗定额
        Map<String, Object> yearSumRatedDataParamMap = new HashMap<>();
        yearSumRatedDataParamMap.put("projectId", projectId);
        yearSumRatedDataParamMap.put("queryTime", queryTime);
        String yearSumRatedDataResult = HttpRequest.get(queryYearSumRatedDataUrl).header("Authorization", authorization).form(yearSumRatedDataParamMap).execute().body();
        JSONObject yearSumRatedData = JSON.parseObject(yearSumRatedDataResult, JSONObject.class);
        BigDecimal yearQuota = new BigDecimal(String.valueOf(yearSumRatedData.get("ratedValue")));
        log.info("日能耗定额：{}，月能耗定额：{}，年能耗定额：{}", dayQuota, monthQuota, yearQuota);

        // 查询当月每日实际能耗
        List<TwentyFourPowerVo> actualUsageList = energyStatisticalMapper.dayStatistical(tableName);
        // 日实际能耗
        BigDecimal day = new BigDecimal(0);
        // 月实际能耗
        BigDecimal month = new BigDecimal(0);
//        if (!CollectionUtils.isEmpty(actualUsageList)) {
//            DateTimeFormatter dtf1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//            String dateStr = dtf1.format(nowDateTime);
//            for (TwentyFourPowerVo twentyFourPowerVo : actualUsageList) {
//                month = month.add(twentyFourPowerVo.getPowerValue());
//                if (Objects.equals(dateStr, twentyFourPowerVo.getTimeFrom())) {
//                    day = twentyFourPowerVo.getPowerValue();
//                }
//                // 设置每日能耗定额
//                twentyFourPowerVo.setRatedValue(rateMap.get(dtf.format(dtf1.parse(twentyFourPowerVo.getTimeFrom()))));
//            }
//        }
        // 年实际能耗
        BigDecimal year = getYear(nowDateTime.getYear());
        log.info("日实际能耗：{}，月实际能耗：{}，年实际能耗：{}", day, month, year);
        // 去年实际能耗
        BigDecimal lastYear = getYear(nowDateTime.getYear() - 1);

        // 日能耗使用率
        BigDecimal dayUsage = BigDecimal.ZERO.compareTo(dayQuota) == 0 ? new BigDecimal(0) : day.divide(dayQuota, RoundingMode.UP);
        // 月能耗使用率
        BigDecimal monthUsage = BigDecimal.ZERO.compareTo(monthQuota) == 0 ? new BigDecimal(0) : month.divide(monthQuota, RoundingMode.UP);
        // 年能耗使用率
        BigDecimal yearUsage = BigDecimal.ZERO.compareTo(yearQuota) == 0 ? new BigDecimal(0) : year.divide(yearQuota, RoundingMode.UP);
        log.info("日能耗使用率：{}，月能耗使用率：{}，年能耗使用率：{}", dayUsage, monthUsage, yearUsage);

        return EnergyStatisticalVo.builder().actualUsageList(actualUsageList)
                .dayQuota(dayQuota).monthQuota(monthQuota).yearQuota(yearQuota)
                .dayUsage(dayUsage).monthUsage(monthUsage).yearUsage(yearUsage)
                .day(day).month(month).year(year).lastYear(lastYear)
                .build();
    }

    @Override
    public List<TwentyFourPowerVo> getWeekEnergyStatistical() {
        String queryTime = DateUtil.format(new Date(), "yyyyMM");
        String tableName = queryTime.concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME).concat("_")
                .concat(buildingId).concat("_e1_t2");
        //前7天额定值
        //如果前7天有上个月数据，需要两张表合并查询
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(new Date());
        calendar.add(Calendar.MONTH, -1);
        String lastMonthQueryTime = DateUtil.format(calendar.getTime(), "yyyyMM");
        String lastMonthTableName = lastMonthQueryTime.concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME)
                .concat("_")
                .concat(buildingId).concat("_e1_t2");
        return energyStatisticalMapper.lastDayStatistical(tableName, lastMonthTableName);
    }

    @Override
    public BigDecimal getDay(LocalDate localDate) {
        int year = localDate.getYear();
        int month = localDate.getMonth().getValue();
        String queryTime = String.valueOf(year) + ((month < 10) ? "0" + month : month);
        String tableName = queryTime.concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME).concat("_")
                .concat(buildingId).concat("_e1_t2");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime timeFrom = LocalDateTime.of(localDate, LocalTime.of(0, 0));
        try{
            return energyStatisticalMapper.getDay(tableName, dtf.format(timeFrom));
        } catch (Exception e) {
            log.error("查询日能耗失败, 表名：{}", tableName);
        }
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getMonth(int year, int month) {
        String queryTime = String.valueOf(year) + ((month < 10) ? "0" + month : month);
        String tableName = queryTime.concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME).concat("_")
                .concat(buildingId).concat("_e1_t2");
        try {
            return energyStatisticalMapper.getMonth(tableName);
        } catch (Exception e) {
            log.error("查询月能耗失败, 表名：{}", tableName);
        }
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getYear(int year) {
        BigDecimal result = new BigDecimal(0);
        LocalDate nowDate = LocalDate.now();
        int nowYear = nowDate.getYear();
        if (year > nowYear) {
            return new BigDecimal(0);
        }
        int monthCount = (year < nowYear) ? 12 : nowDate.getMonth().getValue();
        for (int month = 1; month <= monthCount; month++) {
            try{
                result = result.add(getMonth(year, month));
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
        return result;
    }

}