package com.wanda.epc.service.impl;

import com.wanda.epc.config.Energy24hPowerConfig;
import com.wanda.epc.entity.TB_SAMPLE5MIN_EXT;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.mapper.energy.EnergyStatisticalMapper;
import com.wanda.epc.mapper.energy.TwentyFourPowerMapper;
import com.wanda.epc.service.ITwentyFourPowerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @program: side-collect-service
 * @description: 24小时功率服务实现
 * @author: LianYanFei
 * @create: 2022-08-25 14:25
 **/
@Service
public class TwentyFourPowerServiceImpl implements ITwentyFourPowerService {

    @Resource
    private TwentyFourPowerMapper twentyFourPowerMapper;

    @Value("${energy.powerTableNo}")
    private Integer tableNo;

    @Autowired
    private Energy24hPowerConfig energy24hPowerConfig;

    @Resource
    private EnergyStatisticalMapper energyStatisticalMapper;

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public List<TwentyFourPowerVo> getTwentyFourPower() {
        LocalDateTime startTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0));
        List<Integer> power24h = energy24hPowerConfig.getPower24h();
        List<TwentyFourPowerVo> allData = new ArrayList<>();
        for (Integer recordNo : power24h) {
            TB_SAMPLE5MIN_EXT tb_sample5MIN_ext = energyStatisticalMapper.selectTableName(tableNo, recordNo);
            allData.addAll(twentyFourPowerMapper.getTwentyFourPowerNew(tb_sample5MIN_ext.getSampleTableName(), tb_sample5MIN_ext.getColumnName(), dtf.format(startTime), dtf.format(LocalDateTime.now())));
        }
        Map<String, Double> mergedPowerByTime = allData.stream()
                .collect(Collectors.groupingBy(
                        TwentyFourPowerVo::getTimeFrom,
                        Collectors.summingDouble(value -> value.getPowerValue().doubleValue())
                ));
        // 将合并后的 Map 转换回 List<TwentyFourPowerVo>
        return mergedPowerByTime.entrySet().stream()
                .map(entry -> {
                    TwentyFourPowerVo vo = new TwentyFourPowerVo();
                    vo.setTimeFrom(entry.getKey().split("\\.")[0]);
                    vo.setPowerValue(
                            BigDecimal.valueOf(entry.getValue())
                                    .setScale(1, RoundingMode.HALF_UP)  // 保留1位小数，四舍五入
                    );
                    return vo;
                })
                .sorted(Comparator.comparing(
                        vo -> LocalDateTime.parse(vo.getTimeFrom(), dtf)  // 按时间升序
                ))
                .collect(Collectors.toList());
    }
}