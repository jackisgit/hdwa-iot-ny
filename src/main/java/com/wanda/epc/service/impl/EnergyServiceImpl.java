package com.wanda.epc.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.wanda.epc.common.TemperatureControlProperties;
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
    public List<TwentyFourPowerVo> queryTwentyFourPower(LocalDate nowDate) {
        List<TwentyFourPowerVo> result = new ArrayList<>();
        try {
            LocalDate localDate = Objects.isNull(nowDate) ? LocalDate.now() : nowDate;
            String dateStr = localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            JSONObject formData = JSONUtil.parseObj(powerFormData);
            formData.set("Starttime", dateStr);
            formData.set("Endtime", dateStr);
            String encodedData = URLEncoder.encode("inputs", "UTF-8") + "=" + URLEncoder.encode(formData.toString(), "UTF-8");
            String response = httpClient.sendPost(powerUrl, encodedData, powerCookie);
            JSONObject responseObject = new JSONObject(response);
            JSONArray seriesArray = responseObject.getJSONObject("Charts").getJSONArray("series");
            for (Object seriesObj : seriesArray) {
                JSONObject series = (JSONObject) seriesObj;
                String name = series.getStr("name");
                if ("总能耗".equals(name)) {
                    JSONArray dataArr = series.getJSONArray("data");
                    LocalDateTime localDateTime = LocalDateTime.of(localDate, LocalTime.MIN);
                    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    for (int i = 0; i < dataArr.size(); i++) {
                        BigDecimal powerValue = new BigDecimal(dataArr.get(i).toString());
                        if (powerValue.compareTo(BigDecimal.ZERO) > 0) {
                            TwentyFourPowerVo vo = new TwentyFourPowerVo();
                            vo.setPowerValue(powerValue);
                            LocalDateTime timeFrom = localDateTime.plusHours((i + 1));
                            vo.setTimeFrom(dtf.format(timeFrom));
                            result.add(vo);
                        }
                    }
                }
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
                    vo.setDataSign(values.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP));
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
                    vo.setLocation(entry.getValue());
                    vo.setDataSign(value.setScale(2, RoundingMode.HALF_UP));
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
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.with(LocalTime.MIN);
        List<EnergyTemperature> temperatureList = energyTemperatureMapper.selectList(hourlyTemperatureRequest.getFloor(), startTime, endTime);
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
        LocalDateTime todayDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0));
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
                    .day(defaultValue).month(defaultValue).year(defaultValue)
                    .dayQuota(defaultValue).monthQuota(defaultValue).yearQuota(defaultValue)
                    .build();
        }
        Map<String, BigDecimal> rateMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(ratedData)) {
            rateMap = ratedData.stream().collect(Collectors.toMap(RatedData::getTime, RatedData::getRatedValue, (key1, key2) -> key1));
        }
        // 日能耗定额
        BigDecimal dayQuota = Objects.isNull(rateMap.get(dtf.format(todayDateTime))) ? new BigDecimal(0) : rateMap.get(dtf.format(todayDateTime));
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
        BigDecimal day = powerList.stream().filter(power -> power.getTm().compareTo(todayDateTime) >= 0).map(EnergyPower::getVal).reduce(BigDecimal.ZERO, BigDecimal::add);
        // 月实际能耗
        BigDecimal month = new BigDecimal(0);
        List<TwentyFourPowerVo> actualUsageList = new ArrayList<>();
        DateTimeFormatter dtf1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime monthDateTime = LocalDateTime.of(endTime.getYear(), endTime.getMonth().getValue(), 1, 0, 0);
        long daysBetween = ChronoUnit.DAYS.between(monthDateTime, endTime);
        for (int i = 0; i <= daysBetween; i++) {
            LocalDateTime date = monthDateTime.plusDays(i);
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

    @Override
    public Map<String, BigDecimal> getPowerMap(LocalDateTime nowDateTime) {
        Map<String, BigDecimal> result = new HashMap<>();
        LocalDateTime yearStartTime = LocalDateTime.of(nowDateTime.getYear(), 1, 1, 0, 0);
        List<EnergyPower> powerList = energyPowerMapper.selectList(yearStartTime, nowDateTime);
        // 日实际能耗
        LocalDateTime dayStartTime = nowDateTime.with(LocalTime.MIN);
        BigDecimal dayPower = powerList.stream().filter(power -> power.getTm().compareTo(dayStartTime) >= 0 && power.getTm().compareTo(nowDateTime) <= 0).map(EnergyPower::getVal).reduce(BigDecimal.ZERO, BigDecimal::add);
        // 月实际能耗
        LocalDateTime monthStartTime = LocalDateTime.of(nowDateTime.getYear(), nowDateTime.getMonth().getValue(), 1, 0, 0);
        BigDecimal monthPower = powerList.stream().filter(power -> power.getTm().compareTo(monthStartTime) >= 0 && power.getTm().compareTo(nowDateTime) <= 0).map(EnergyPower::getVal).reduce(BigDecimal.ZERO, BigDecimal::add);
        // 年实际能耗
        BigDecimal yearPower = powerList.stream().map(EnergyPower::getVal).reduce(BigDecimal.ZERO, BigDecimal::add);
        log.info("日实际能耗：{}，月实际能耗：{}，年实际能耗：{}", dayPower, monthPower, yearPower);
        result.put("dayPower", dayPower);
        result.put("monthPower", monthPower);
        result.put("yearPower", yearPower);
        return result;
    }

    @Override
    public void syncPower(LocalDateTime nowDateTime) {
        LocalDateTime localDateTime = Objects.isNull(nowDateTime) ? LocalDateTime.now() : nowDateTime;
        List<TwentyFourPowerVo> powerVoList = this.queryTwentyFourPower(localDateTime.toLocalDate());
        if (CollectionUtil.isNotEmpty(powerVoList)) {
            LocalDateTime startTime = localDateTime.with(LocalTime.MIN);
            List<EnergyPower> energyPowerList = energyPowerMapper.selectList(startTime, localDateTime);
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            List<EnergyPower> addList = powerVoList.stream()
                    .filter(obj -> energyPowerList.stream().noneMatch(other -> Objects.equals(dtf.format(other.getTm()), obj.getTimeFrom())))
                    .map(obj -> new EnergyPower(LocalDateTime.parse(obj.getTimeFrom(), dtf), obj.getPowerValue()))
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(addList)) {
                energyPowerMapper.batchInsert(addList);
            }
        }
    }

    @Override
    public void syncFloorTemperature() {
        List<TemperatureControlVo> floorDataList = queryFloorData();
        if (CollectionUtil.isNotEmpty(floorDataList)) {
            LocalDateTime nowDateTime = LocalDateTime.now();
            List<EnergyTemperature> addList = new ArrayList<>();
            for (TemperatureControlVo vo : floorDataList) {
                EnergyTemperature temperature = new EnergyTemperature();
                temperature.setFloor(vo.getFloorName());
                temperature.setTime(nowDateTime);
                temperature.setSignData(vo.getDataSign());
                addList.add(temperature);
            }
            energyTemperatureMapper.batchInsert(addList);
        }
    }

}