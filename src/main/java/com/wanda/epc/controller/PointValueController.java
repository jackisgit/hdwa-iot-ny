package com.wanda.epc.controller;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.nypt.common.iotdb.util.IotdbUtil;
import com.wanda.epc.common.RedisUtil;
import com.wanda.epc.common.api.Result;
import com.wanda.epc.entity.dto.PointValueQuery;
import com.wanda.epc.entity.vo.PointValueVo;
import com.wanda.epc.entity.vo.StatData;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.iotdb.session.pool.SessionDataSetWrapper;
import org.apache.iotdb.tsfile.read.common.Field;
import org.apache.iotdb.tsfile.read.common.RowRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/side/point_value")
@Slf4j
public class PointValueController {
    @Resource
    private IotdbUtil iotdbUtil;
    @Autowired
    RedisUtil redisUtil;

    @PostMapping("/query")
    Result<List<PointValueVo>> queryPointValue(@RequestBody PointValueQuery pointValueQuery) {
        String redisKey = "pointValue";
        List<PointValueVo> result = new ArrayList<>();
        List<String> points = pointValueQuery.getPoints();
        for (String point : points) {
            PointValueVo pointValueVo = new PointValueVo();
            // 将点位拆分为设备和属性
            if (StringUtils.isBlank(point)) {
                continue;
            }
            Object totalPowerObj = redisUtil.hget(redisKey, point);
            if (totalPowerObj != null) {
                pointValueVo = JSON.parseObject(totalPowerObj.toString(), PointValueVo.class);
                result.add(pointValueVo);
                continue;
            }
            int index = point.lastIndexOf("_");
            if (index == -1) {
                continue;
            }
            String eqId = point.substring(0, index);
            String paramName = point.substring(index + 1);
            if (StringUtils.isBlank(eqId) || StringUtils.isBlank(paramName)) {
                continue;
            }

            // 从 iotdb中查询点位的最新采集值
            String sql = "select last " + paramName + " from root.wd." + eqId;
            List<TwentyFourPowerVo> iotLastData = getIotLastData(sql);
            if (CollectionUtils.isEmpty(iotLastData)) {
                continue;
            }
            pointValueVo = PointValueVo.builder()
                    .point(point)
                    .value(iotLastData.get(0).getPowerValue().doubleValue())
                    .time(iotLastData.get(0).getTimeFrom())
                    .build();
            redisUtil.hset(redisKey, point, JSON.toJSONString(pointValueVo), 300);
            result.add(pointValueVo);
        }
        return Result.data(result);
    }

    public List<TwentyFourPowerVo> getIotLastData(String sql) {
        List<StatData> result = new ArrayList<>();
        try (SessionDataSetWrapper sessionDataSetWrapper = iotdbUtil.query(sql)) {
            while (sessionDataSetWrapper.hasNext()) {
                RowRecord next = sessionDataSetWrapper.next();
                List<Field> fields = next.getFields();
                StatData statData = new StatData();
                statData.setCountTime(new Date(next.getTimestamp()));
                statData.setData(Double.valueOf(fields.get(1).getStringValue()));
                result.add(statData);
            }
        } catch (Exception e) {
            log.error("查询iotdb数据库失败, sql[{}]", sql, e);
        }
        return result.stream()
                .map(statData -> TwentyFourPowerVo.builder()
                        // 时间转换为 yyyy-MM-dd HH:mm:ss
                        .timeFrom(DateUtil.format(statData.getCountTime(), "yyyy-MM-dd HH:mm:ss"))
                        .powerValue(BigDecimal.valueOf(statData.getData()))
                        .build())
                .collect(Collectors.toList());
    }
}
