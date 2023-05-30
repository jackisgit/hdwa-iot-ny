package com.wanda.epc.device;

import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.wanda.epc.common.constant.SideConstant;
import com.wanda.epc.constant.CollectConstant;
import com.wanda.epc.entity.dto.RatedData;
import com.wanda.epc.entity.request.EnergyStatisticalRequest;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.mapper.tenement.EnergyStatisticalMapper;
import com.wanda.epc.param.DeviceMessage;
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
 * @author LianYanFei
 * @version 1.0
 * @project iot-epc-module
 * @description 能源管理
 * @date 2023/5/19 10:00:41
 */
@Service
@Slf4j
public class SideServiceDevice extends BaseDevice {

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

    @Value("${authorization}")
    private String authorization;

    @Value("${wd.projectId}")
    private String projectId;

    @Value("${epc.buildingId}")
    private String buildingId;

    @Override
    public void sendMessage(DeviceMessage dm) {
        if (dm != null) {
            commonDevice.sendMessage(dm);
        }
    }

    @Override
    public boolean processData() throws Exception {
        //日能耗
        String queryTime = DateUtil.format(new Date(), "yyyyMM");
        String queryDayTime = DateUtil.format(new Date(), "yyyyMMdd");
        String tableName = queryTime.concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME).concat("_")
                .concat(buildingId).concat("_e1_t2");
        //今日定额
        Map<String, Object> daySumRatedDataParamMap = new HashMap<>();
        daySumRatedDataParamMap.put("projectId", projectId);
        daySumRatedDataParamMap.put("queryTime", queryDayTime);
        String daySumRatedDataResult = HttpRequest.get(queryDaySumRatedDataUrl).header("Authorization", authorization).form(daySumRatedDataParamMap).execute().body();
        RatedData daySumRatedData = JSON.parseObject(daySumRatedDataResult, RatedData.class);
        log.info("日定额：{}",JSON.toJSONString(daySumRatedData));

        Map<String, Object> ratedDataParamMap = new HashMap<>();
        ratedDataParamMap.put("projectId", projectId);
        ratedDataParamMap.put("queryTime", queryTime);
        String body1 = HttpRequest.get(queryRatedDataUrl).header("Authorization", authorization).form(ratedDataParamMap).execute().body();
        List<RatedData> ratedData = JSON.parseArray(body1, RatedData.class);

        Map<String, Double> rateMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(ratedData)) {
            rateMap = ratedData.stream().collect(Collectors.toMap(RatedData::getTime, RatedData::getRatedValue));
        }


        //月额定值
        Map<String, Object> monthSumRatedDataParamMap = new HashMap<>();
        monthSumRatedDataParamMap.put("projectId", projectId);
        monthSumRatedDataParamMap.put("queryTime", queryTime);
        String monthSumRatedDataResult = HttpRequest.get(queryMonthSumRatedDataUrl).header("Authorization", authorization).form(monthSumRatedDataParamMap).execute().body();
        RatedData monthSumRatedData = JSON.parseObject(monthSumRatedDataResult, RatedData.class);
        log.info("月定额：{}",JSON.toJSONString(monthSumRatedData));

        Double monthSumRated = monthSumRatedData.getRatedValue();
        BigDecimal monthRated = BigDecimal.valueOf(monthSumRated);

        //年额定值
        Map<String, Object> yearSumRatedDataParamMap = new HashMap<>();
        yearSumRatedDataParamMap.put("projectId", projectId);
        yearSumRatedDataParamMap.put("queryTime", queryTime);
        String yearSumRatedDataResult = HttpRequest.get(queryYearSumRatedDataUrl).header("Authorization", authorization).form(yearSumRatedDataParamMap).execute().body();
        RatedData yearSumRatedData = JSON.parseObject(yearSumRatedDataResult, RatedData.class);
        log.info("年定额：{}",JSON.toJSONString(yearSumRatedData));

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
            yearCount = yearCount + getMonth(calendarNow.get(Calendar.YEAR), i + 1, buildingId);
        }
        //5.算出去年能耗总数
        for (int i = 0; i <= 12; i++) {
            lastYearCount = lastYearCount + getMonth(calendarNow.get(Calendar.YEAR) - 1, i + 1, buildingId);
        }
        BigDecimal yearRated = BigDecimal.valueOf(Double.valueOf(yearSumRatedData.getRatedValue()));
        BigDecimal yearUsage = BigDecimal.valueOf(yearCount).divide(yearRated, RoundingMode.UP);
        log.info("年能耗预算使用率结果集：{}", yearUsage);
        //6.算出周能耗
        Double week = energyStatisticalMapper.weekStatistical(tableName);
        log.info("=========日能耗：{} 月能耗：{} 年能耗：{}============",day,monthStatistical,yearCount);
//        日能耗：DailyAccE
//        月能耗：MonthlyAccE
//        年能耗：YearlyAccE
        DeviceMessage dailyAccE = deviceParamMap.get("EMCU_DailyAccE");
        if (Objects.nonNull(dailyAccE)){
            String value = String.valueOf(day);
            dailyAccE.setValue(value);
            log.info("发送日能耗：{}", JSON.toJSONString(dailyAccE));
            sendMessage(dailyAccE);
        }
        DeviceMessage MonthlyAccE = deviceParamMap.get("EMCU_MonthlyAccE");
        if (Objects.nonNull(MonthlyAccE)){
            String value = String.valueOf(monthStatistical);
            MonthlyAccE.setValue(value);
            log.info("发送月能耗：{}", JSON.toJSONString(MonthlyAccE));
            sendMessage(MonthlyAccE);
        }
        DeviceMessage YearlyAccE = deviceParamMap.get("EMCU_YearlyAccE");
        if (Objects.nonNull(YearlyAccE)){
            String value = String.valueOf(yearCount);
            YearlyAccE.setValue(value);
            log.info("发送年能耗：{}", JSON.toJSONString(YearlyAccE));
            sendMessage(YearlyAccE);
        }
        return true;
    }

    @Override
    public void dispatchCommand(String meter, Integer funcid, String value, String message) throws Exception {

    }

    @Override
    public boolean processData(String... obj) throws Exception {
        return false;
    }

    public List<TwentyFourPowerVo> getWeekEnergyStatistical(EnergyStatisticalRequest request) {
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
