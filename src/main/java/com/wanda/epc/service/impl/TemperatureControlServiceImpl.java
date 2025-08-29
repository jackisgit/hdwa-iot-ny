package com.wanda.epc.service.impl;

import cn.hutool.core.date.DateUtil;
import com.wanda.epc.common.TemperatureControlProperties;
import com.wanda.epc.entity.TB_SAMPLE5MIN_EXT;
import com.wanda.epc.entity.dto.TemperatureControlDto;
import com.wanda.epc.entity.original.Temperature;
import com.wanda.epc.entity.request.HourlyTemperatureRequest;
import com.wanda.epc.entity.vo.HourlyTemperatureVo;
import com.wanda.epc.entity.vo.SignDataVo;
import com.wanda.epc.entity.vo.TemperatureControlVo;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.mapper.energy.EnergyStatisticalMapper;
import com.wanda.epc.mapper.original.TemperatureControlMapper;
import com.wanda.epc.service.ITemperatureControlService;
import com.wanda.epc.service.ITemperatureService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
 * @description: 温控点位服务实现
 * @author: LianYanFei
 * @create: 2022-08-26 11:38
 **/
@Slf4j
@Service
public class TemperatureControlServiceImpl implements ITemperatureControlService {


    @Resource
    private TemperatureControlMapper temperatureControlMapper;

    @Autowired
    private ITemperatureService iTemperatureService;

    @Resource
    private TemperatureControlProperties temperatureControlProperties;

    @Resource
    private EnergyStatisticalMapper energyStatisticalMapper;

    @Value("${temperature.floorTableNo}")
    private Integer floorTableNo;

    @Value("${temperature.pointTableNo}")
    private Integer pointTableNo;

    @Value("${epc.buildingId}")
    private String buildingId;

    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Override
    public List<TemperatureControlVo> getFloorData() {
        List<TemperatureControlVo> resultList = new ArrayList<>();
        String month = DateUtil.format(new Date(), "yyyyMM");
        String tableName = month.concat("_monthdata_").concat(buildingId);
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).build();
        for (Map.Entry<String, String> floor : temperatureControlProperties.getFloorMap().entrySet()) {
            TemperatureControlVo temperatureControlVo = new TemperatureControlVo();
            temperatureControlVo.setFloorName(floor.getKey());
            List<String> signList = Arrays.asList(floor.getValue().split(","));
            temperatureControlVo.setDataSign(temperatureControlMapper.getData(controlDto, signList));
            resultList.add(temperatureControlVo);
        }
        return resultList;
    }

    @Override
    public List<TemperatureControlVo> getFloorList(String type) {
        List<Temperature> temperatures = iTemperatureService.queryList(type);
        List<TemperatureControlVo> list = new ArrayList<>();
        if (!CollectionUtils.isEmpty(temperatures)) {
            list = temperatures.stream().map(temperature -> {
                TemperatureControlVo temperatureControlVo = new TemperatureControlVo();
                int duration = temperature.getDuration();
                if (duration <= 12 && duration >= 6) {
                    temperatureControlVo.setTime(duration * 5);
                    temperatureControlVo.setColour(1);
                } else if (duration >= 12) {
                    temperatureControlVo.setTime(duration * 5);
                    temperatureControlVo.setColour(2);
                } else {
                    temperatureControlVo.setTime(0);
                    temperatureControlVo.setColour(0);
                }
                temperatureControlVo.setFloorName(temperature.getPoint());
                temperatureControlVo.setDataSign(temperature.getData() != null ? temperature.getData() : 0);
                return temperatureControlVo;
            }).collect(Collectors.toList());
        }
        return list;
    }

    @Override
    public List<TemperatureControlVo> getTemperatureData() {
        List<TemperatureControlVo> result = new ArrayList<>();
        String month = DateUtil.format(new Date(), "yyyyMM");
        String tableName = month.concat("_monthdata_").concat(buildingId);
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).build();
        List<String> list = new ArrayList<>(temperatureControlProperties.getPointMap().keySet());
        List<SignDataVo> temperatureDataList = temperatureControlMapper.getTemperatureData(controlDto, list);
        for (String sign : list) {
            SignDataVo signDataVo = temperatureDataList.stream().filter((data) -> Objects.equals(sign, data.getDataSign())).findAny().orElse(null);
            String localName = temperatureControlProperties.getPointMap().get(sign);
            if (Objects.nonNull(signDataVo)) {
                TemperatureControlVo vo = new TemperatureControlVo();
                vo.setLocation(localName);
                vo.setDataSign(signDataVo.getData());
                result.add(vo);
            } else {
                log.error("温控点位无数据，请检查数据库数据. tableName: {}, sign: {}, localName: {}", tableName, sign, localName);
            }
        }
        return result;
    }

    @Override
    public List<TemperatureControlVo> getTemperatureList(String type) {
        List<TemperatureControlVo> list = new ArrayList<>();
        List<Temperature> temperatures = iTemperatureService.queryList(type);
        if (!CollectionUtils.isEmpty(temperatures)) {
            temperatures.forEach(temperature -> {
                TemperatureControlVo temperatureControlVo = new TemperatureControlVo();
                int duration = temperature.getDuration();
                if (duration <= 12 && duration >= 6) {
                    temperatureControlVo.setTime(duration * 5);
                    temperatureControlVo.setColour(1);
                } else if (duration >= 12) {
                    temperatureControlVo.setTime(duration * 5);
                    temperatureControlVo.setColour(1);
                } else {
                    temperatureControlVo.setTime(0);
                    temperatureControlVo.setColour(0);
                }
                temperatureControlVo.setLocation(temperature.getPoint());
                temperatureControlVo.setDataSign(temperature.getData() != null ? temperature.getData() : 0);
                list.add(temperatureControlVo);
            });
        }
        return list;
    }

    @Override
    public List<HourlyTemperatureVo> getHourlyTemperature(HourlyTemperatureRequest hourlyTemperatureRequest) {
        String sign = temperatureControlProperties.getFloorMap().get(hourlyTemperatureRequest.getFloor());
        if (StringUtils.isBlank(sign)) {
            return new ArrayList<>();
        }
        String month = DateUtil.format(new Date(), "yyyyMM");
        String startTime = DateUtil.format(DateUtil.beginOfDay(new Date()), "yyyy-MM-dd");
        String tableName = month.concat("_monthdata_").concat(buildingId);
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).startTime(startTime).build();
        List<String> signList = Arrays.asList(sign.split(","));
        return temperatureControlMapper.getHourlyTemperature(controlDto, signList);
    }

    private Double queryTemperature(String tableName, List<String> signList) {
        TemperatureControlDto controlDto = TemperatureControlDto.builder().funcId("209").tableName(tableName).build();
        return temperatureControlMapper.getData(controlDto, signList);
    }


    /**
     * 获取楼层数据
     *
     * @return
     */
    @Override
    public List<TemperatureControlVo> getFloorDataNew() {
        List<TemperatureControlVo> resultList = new ArrayList<>();

        for (Map.Entry<String, String> floor : temperatureControlProperties.getFloorMap().entrySet()) {
            TemperatureControlVo temperatureControlVo = new TemperatureControlVo();
            temperatureControlVo.setFloorName(floor.getKey());
            String[] recordNoList = floor.getValue().split(",");

            List<BigDecimal> dataList = new ArrayList<>();
            for (String recordNo : recordNoList) {
                TB_SAMPLE5MIN_EXT tb_sample5MIN_ext = energyStatisticalMapper.selectTableName(floorTableNo, Integer.valueOf(recordNo));
                TwentyFourPowerVo data = energyStatisticalMapper.queryData(tb_sample5MIN_ext.getSampleTableName(), tb_sample5MIN_ext.getColumnName());
                dataList.add(data.getPowerValue());
            }
            BigDecimal data = calculateAverage(dataList);
            temperatureControlVo.setDataSign(data.doubleValue());
            resultList.add(temperatureControlVo);
        }
        return resultList;
    }

    /**
     * 获取温控点位数据
     *
     * @return
     */
    @Override
    public List<TemperatureControlVo> getTemperatureDataNew() {
        List<TemperatureControlVo> result = new ArrayList<>();
        List<String> list = new ArrayList<>(temperatureControlProperties.getPointMap().keySet());

        for (String recordNo : list) {
            String localName = temperatureControlProperties.getPointMap().get(recordNo);
            TB_SAMPLE5MIN_EXT tb_sample5MIN_ext = energyStatisticalMapper.selectTableName(pointTableNo, Integer.valueOf(recordNo));
            TwentyFourPowerVo data = energyStatisticalMapper.queryData(tb_sample5MIN_ext.getSampleTableName(), tb_sample5MIN_ext.getColumnName());
            TemperatureControlVo vo = new TemperatureControlVo();
            vo.setLocation(localName);
            vo.setDataSign(data.getPowerValue().setScale(1, RoundingMode.HALF_UP).doubleValue());
            result.add(vo);
        }
        return result;
    }


    @Override
    public List<HourlyTemperatureVo> getHourlyTemperatureNew(HourlyTemperatureRequest hourlyTemperatureRequest) {
        String recordNoString = temperatureControlProperties.getFloorMap().get(hourlyTemperatureRequest.getFloor());
        if (StringUtils.isBlank(recordNoString)) {
            return new ArrayList<>();
        }

        LocalDateTime nowDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0));
        String[] recordNoList = recordNoString.split(",");

        List<TwentyFourPowerVo> allDataList = new ArrayList<>();

        for (String recordNo : recordNoList) {
            TB_SAMPLE5MIN_EXT tb_sample5MIN_ext = energyStatisticalMapper.selectTableName(floorTableNo, Integer.valueOf(recordNo));
            List<TwentyFourPowerVo> dataList = energyStatisticalMapper.queryHourlyTemperatureList(tb_sample5MIN_ext.getSampleTableName(), tb_sample5MIN_ext.getColumnName(), dtf.format(nowDateTime), dtf.format(LocalDateTime.now()));
            allDataList.addAll(dataList);
        }
        return calculateAverageFloor(allDataList);
    }


    /**
     * 计算平均值
     *
     * @param dataList
     * @return
     */
    public BigDecimal calculateAverage(List<BigDecimal> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            throw new IllegalArgumentException("数据列表不能为空");
        }
        // 1. 计算总和
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal num : dataList) {
            sum = sum.add(num);
        }

        // 2. 计算平均值
        BigDecimal count = new BigDecimal(dataList.size());
        return sum.divide(count, 2, RoundingMode.HALF_UP); // 保留2位小数，四舍五入
    }

    /**
     * 计算楼层平均值
     *
     * @param dataList
     * @return
     */
    public List<HourlyTemperatureVo> calculateAverageFloor(List<TwentyFourPowerVo> dataList) {
        Map<LocalDateTime, List<TwentyFourPowerVo>> groupedByTime = dataList.stream()
                .collect(Collectors.groupingBy(
                        vo -> LocalDateTime.parse(vo.getTimeFrom().split("\\.")[0], dtf)
                ));

        // 计算每组的平均值
        return groupedByTime.entrySet().stream()
                .map(entry -> {
                    LocalDateTime time = entry.getKey();
                    List<BigDecimal> values = entry.getValue().stream()
                            .map(TwentyFourPowerVo::getPowerValue)
                            .collect(Collectors.toList());

                    // 计算平均值
                    BigDecimal sum = values.stream()
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal average = sum.divide(
                            new BigDecimal(values.size()),
                            2,
                            RoundingMode.HALF_UP
                    );

                    // 将 LocalDateTime 格式化为 String
                    String formattedTime = time.format(dtf);
                    HourlyTemperatureVo vo = new HourlyTemperatureVo();
                    vo.setTime(formattedTime);
                    vo.setSignData(average.doubleValue());
                    return vo;
                })
                .sorted(Comparator.comparing(HourlyTemperatureVo::getTime))
                .collect(Collectors.toList());
    }
}