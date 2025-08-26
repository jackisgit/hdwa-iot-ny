package com.wanda.epc.service.impl;


import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.wanda.epc.common.constant.SideConstant;
import com.wanda.epc.entity.TB_SAMPLE5MIN_EXT;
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
import java.time.temporal.TemporalAdjusters;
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

    @Value("${energy.statistical.tableNo}")
    private Integer tableNo;
    @Value("${energy.statistical.dayRecordNo}")
    private Integer dayRecordNo;
    @Value("${energy.statistical.monRecordNo}")
    private Integer monRecordNo;
    @Value("${energy.statistical.yearRecordNo}")
    private Integer yearRecordNo;

    @Override
    public EnergyStatisticalVo getEnergyStatistical() {
        String queryTime = DateUtil.format(new Date(), "yyyyMM");
        LocalDateTime nowDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0));
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime firstDayOfMonth = now.with(TemporalAdjusters.firstDayOfMonth())
                .withHour(0)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
        // 当月每日能耗定额
        Map<String, Object> ratedDataParamMap = new HashMap<>();
        ratedDataParamMap.put("projectId", projectId);
        ratedDataParamMap.put("queryTime", queryTime);
        String body1 = HttpRequest.get(queryRatedDataUrl).header("Authorization", authorization).form(ratedDataParamMap).execute().body();
        List<RatedData> ratedData = JSON.parseArray(body1, RatedData.class);
        ratedData.removeIf(d -> StringUtils.isBlank(d.getTime()) || Objects.isNull(d.getRatedValue()));
        Map<String, BigDecimal> rateMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(ratedData)) {
            rateMap = ratedData.stream().collect(Collectors.toMap(RatedData::getTime, RatedData::getRatedValue, (key1, key2) -> key1));
        }
        // 日能耗定额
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
        BigDecimal yearQuota = new BigDecimal("0");
        if (yearSumRatedData != null) {
            yearQuota = new BigDecimal(String.valueOf(yearSumRatedData.get("ratedValue")));
        }
        log.info("日能耗定额：{}，月能耗定额：{}，年能耗定额：{}", dayQuota, monthQuota, yearQuota);

        // 查询当月每日实际能耗
        TB_SAMPLE5MIN_EXT tb_sample5MIN_ext = energyStatisticalMapper.selectTableName(tableNo, dayRecordNo);
        List<TwentyFourPowerVo> actualUsageList = energyStatisticalMapper.queryDayDataList(tb_sample5MIN_ext.getSampleTableName(), tb_sample5MIN_ext.getColumnName(), dtf.format(firstDayOfMonth), dtf.format(now));

        // 日实际能耗
        BigDecimal day = getDay();
        // 月实际能耗
        BigDecimal month = getMonth();
        // 年实际能耗
        BigDecimal year = getYear();
        // 去年实际能耗
        BigDecimal lastYear = new BigDecimal(0);
        log.info("日实际能耗：{}，月实际能耗：{}，年实际能耗：{}", day, month, year);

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
    public BigDecimal getDay() {
        try {
            TB_SAMPLE5MIN_EXT tb_sample5MIN_ext = energyStatisticalMapper.selectTableName(tableNo, dayRecordNo);
            TwentyFourPowerVo data = energyStatisticalMapper.queryData(tb_sample5MIN_ext.getSampleTableName(), tb_sample5MIN_ext.getColumnName());
            return data.getPowerValue();
        } catch (Exception e) {
            log.error("查询日能耗失败", e);
        }
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getMonth() {
        try {
            TB_SAMPLE5MIN_EXT tb_sample5MIN_ext = energyStatisticalMapper.selectTableName(tableNo, monRecordNo);
            TwentyFourPowerVo data = energyStatisticalMapper.queryData(tb_sample5MIN_ext.getSampleTableName(), tb_sample5MIN_ext.getColumnName());
            return data.getPowerValue();
        } catch (Exception e) {
            log.error("查询月能耗失败", e);
        }
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getYear() {
        try {
            TB_SAMPLE5MIN_EXT tb_sample5MIN_ext = energyStatisticalMapper.selectTableName(tableNo, yearRecordNo);
            TwentyFourPowerVo data = energyStatisticalMapper.queryData(tb_sample5MIN_ext.getSampleTableName(), tb_sample5MIN_ext.getColumnName());
            return data.getPowerValue();
        } catch (Exception e) {
            log.error("查询年能耗失败", e);
        }
        return BigDecimal.ZERO;
    }

}