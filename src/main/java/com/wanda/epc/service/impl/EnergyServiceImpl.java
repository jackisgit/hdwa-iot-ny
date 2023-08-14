package com.wanda.epc.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wanda.epc.common.TemperatureControlProperties;
import com.wanda.epc.common.constant.SideConstant;
import com.wanda.epc.entity.dto.RatedData;
import com.wanda.epc.entity.energy.EnergyPower;
import com.wanda.epc.entity.energy.EnergyTemperature;
import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.vo.EnergyStatisticalVo;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.mapper.energy.EnergyPowerMapper;
import com.wanda.epc.mapper.energy.EnergyTemperatureMapper;
import com.wanda.epc.service.IEnergyService;
import com.wanda.epc.utils.HTTPClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;

import javax.annotation.Resource;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <p>
 * 能源接口
 * </p>
 *
 * @author chenxin
 * @since 2023/8/14
 */
@Slf4j
@Service
public class EnergyServiceImpl implements IEnergyService {

    @Resource
    private HTTPClient httpClient;

    @Resource
    private TemperatureControlProperties temperatureControlProperties;

    @Resource
    private EnergyTemperatureMapper energyTemperatureMapper;

    @Resource
    private EnergyPowerMapper energyPowerMapper;

    @Value("${power.url}")
    private String powerUrl;

    @Value("${power.formData}")
    private String powerFormData;

    @Value("${power.cookie}")
    private String powerCookie;

    @Value("${queryRatedDataUrl}")
    private String queryRatedDataUrl;

    @Value("${queryYearSumRatedDataUrl}")
    private String queryYearSumRatedDataUrl;

    @Value("${wd.projectId}")
    private String projectId;

    @Value("${authorization}")
    private String authorization;

    @Override
    public List<TwentyFourPowerVo> queryTwentyFourPower() {
        List<TwentyFourPowerVo> result = new ArrayList<>();
        try {
            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            JSONObject formData = JSONUtil.parseObj(powerFormData);
            formData.set("StartTime", dateStr);
            formData.set("EndTime", dateStr);
            String encodedData = URLEncoder.encode("inputs", "UTF-8") + "=" + URLEncoder.encode(formData.toString(), "UTF-8");
            String response = httpClient.sendPost(powerUrl, encodedData, powerCookie);
            JSONObject responseObject = new JSONObject(response);
            JSONArray orderList = responseObject.getJSONArray("OrderLst");
            for (int i = 0; i < orderList.size(); i++) {
                JSONObject obj = JSONUtil.parseObj(orderList.get(i));
                TwentyFourPowerVo vo = new TwentyFourPowerVo();
                vo.setPowerValue(obj.getBigDecimal("Val"));
                vo.setTimeFrom(obj.getStr("Tm"));
                result.add(vo);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    @Override
    public List<TemperatureControlVo> queryFloorData() {
        List<TemperatureControlVo> result = new ArrayList<>();
        Map<String, String> floorMap = temperatureControlProperties.getFloorMap();
        Set<String> pointSet = new HashSet<>();
        floorMap.forEach((key, value) -> pointSet.addAll(Arrays.asList(value.split(";"))));
        String pointParam = String.join(";", pointSet);
        try {
            String response = httpClient.sendPost(temperatureControlProperties.getUrl(), temperatureControlProperties.getFormData().replace("#{pointParam}", pointParam), null);
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputSource inputSource = new InputSource(new StringReader(response));
            Document document = builder.parse(inputSource);
            Node dataNode = document.getElementsByTagName("sReturn").item(0);
            JSONObject responseObject = new JSONObject(dataNode.getTextContent());
            JSONArray dataList = responseObject.getJSONArray("data");
            Map<String, BigDecimal> dataMap = new HashMap<>();
            for (int i = 0; i < dataList.size(); i++) {
                JSONObject obj = JSONUtil.parseObj(dataList.get(i));
                dataMap.put(obj.getStr("id"), obj.getBigDecimal("value"));
            }
            for (Map.Entry<String, String> entry : floorMap.entrySet()) {
                BigDecimal values = new BigDecimal(0);
                int count = 0;
                String[] pointList = entry.getValue().split(";");
                for (String point : pointList) {
                    BigDecimal value = dataMap.get(point);
                    if (value != null) {
                        values = values.add(value);
                        count++;
                    }
                }
                if (count != 0) {
                    TemperatureControlVo vo = new TemperatureControlVo();
                    vo.setFloorName(entry.getKey());
                    vo.setDataSign(values.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP).doubleValue());
                    result.add(vo);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    @Override
    public List<TemperatureControlVo> queryTemperatureData() {
        List<TemperatureControlVo> result = new ArrayList<>();
        Map<String, String> pointMap = temperatureControlProperties.getPointMap();
        String pointParam = String.join(";", pointMap.keySet());
        try {
            String response = httpClient.sendPost(temperatureControlProperties.getUrl(), temperatureControlProperties.getFormData().replace("#{pointParam}", pointParam), null);
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputSource inputSource = new InputSource(new StringReader(response));
            Document document = builder.parse(inputSource);
            Node dataNode = document.getElementsByTagName("sReturn").item(0);
            JSONObject responseObject = new JSONObject(dataNode.getTextContent());
            JSONArray dataList = responseObject.getJSONArray("data");
            Map<String, BigDecimal> dataMap = new HashMap<>();
            for (int i = 0; i < dataList.size(); i++) {
                JSONObject obj = JSONUtil.parseObj(dataList.get(i));
                dataMap.put(obj.getStr("id"), obj.getBigDecimal("value"));
            }
            for (Map.Entry<String, String> entry : pointMap.entrySet()) {
                BigDecimal value = dataMap.get(entry.getKey());
                if (value != null) {
                    TemperatureControlVo vo = new TemperatureControlVo();
                    vo.setFloorName(entry.getValue());
                    vo.setDataSign(value.setScale(2, RoundingMode.HALF_UP).doubleValue());
                    result.add(vo);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    @Override
    public List<HourlyTemperatureVo> getHourlyTemperature(HourlyTemperatureRequest hourlyTemperatureRequest) {
        List<HourlyTemperatureVo> result = new ArrayList<>();
        List<EnergyTemperature> temperatureList = energyTemperatureMapper.selectList(hourlyTemperatureRequest.getFloor(), LocalDateTime.now().with(LocalTime.MIN));
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        temperatureList.forEach(temperature -> {
            HourlyTemperatureVo vo = new HourlyTemperatureVo();
            vo.setSignData(temperature.getSignData().setScale(2, RoundingMode.HALF_UP).doubleValue());
            vo.setTime(dtf.format(temperature.getTime()));
            result.add(vo);
        });
        return result;
    }

    @Override
    public EnergyStatisticalVo getEnergyStatistical() {
        String queryTime = DateUtil.format(new Date(), "yyyyMM");
        LocalDateTime nowDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0));
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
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
        com.alibaba.fastjson.JSONObject yearSumRatedData = JSON.parseObject(yearSumRatedDataResult, com.alibaba.fastjson.JSONObject.class);
        BigDecimal yearQuota = new BigDecimal(String.valueOf(yearSumRatedData.get("ratedValue")));
        log.info("日能耗定额：{}，月能耗定额：{}，年能耗定额：{}", dayQuota, monthQuota, yearQuota);

        // 查询当年实际能耗
        LocalDateTime endTime = LocalDateTime.now();
        List<EnergyPower> powerList = energyPowerMapper.selectList(LocalDateTime.of(endTime.getYear(), 1, 1, 0, 0), endTime);
        // 日实际能耗
        BigDecimal day = powerList.stream().filter(power -> power.getTm().compareTo(nowDateTime) >= 0).map(EnergyPower::getVal).reduce(BigDecimal.ZERO, BigDecimal::add);
        // 月实际能耗
        BigDecimal month = new BigDecimal(0);
        List<TwentyFourPowerVo> actualUsageList = new ArrayList<>();
        DateTimeFormatter dtf1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime dateTime = LocalDateTime.of(endTime.getYear(), endTime.getMonth().getValue(), 1, 0, 0);
        long daysBetween = ChronoUnit.DAYS.between(dateTime, endTime);
        for (int i = 0; i <= daysBetween; i++) {
            LocalDateTime date = dateTime.plusDays(i);
            TwentyFourPowerVo vo = new TwentyFourPowerVo();
            vo.setTimeFrom(dtf1.format(date));
            vo.setRatedValue(rateMap.get(dtf.format(date)));
            BigDecimal powerValue = powerList.stream().filter(power -> power.getTm().compareTo(date) >= 0 && power.getTm().compareTo(date.with(LocalTime.MAX)) <= 0).map(EnergyPower::getVal).reduce(BigDecimal.ZERO, BigDecimal::add);
            vo.setPowerValue(powerValue);
            actualUsageList.add(vo);
            month = month.add(powerValue);
        }
        // 年实际能耗
        BigDecimal year = powerList.stream().map(EnergyPower::getVal).reduce(BigDecimal.ZERO, BigDecimal::add);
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
                .day(day).month(month).year(year)
                .build();
    }

}