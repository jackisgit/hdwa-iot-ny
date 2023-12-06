package com.wanda.epc.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.service.ITwentyFourPowerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @program: side-collect-service
 * @description: 24小时功率服务实现
 * @author: LianYanFei
 * @create: 2022-08-25 14:25
 **/
@Service
@Slf4j
public class TwentyFourPowerServiceImpl implements ITwentyFourPowerService {

    @Value("${epc.buildingId}")
    private String buildingId;
    @Value("${totalPowerUrl}")
    private String totalPowerUrl;

    @Override
    public List<TwentyFourPowerVo> getTwentyFourPower() {
        Map<String, Object> ratedDataParamMap = new HashMap<>();
        ratedDataParamMap.put("projectId", buildingId);
        String response = HttpRequest.post(totalPowerUrl).form(ratedDataParamMap).execute().body();
        try {
            return JSONUtil.toList(response, TwentyFourPowerVo.class);
        } catch (Exception e) {
            log.error("24小时功率数据能源平台返回信息：{}", response);
            log.error("24小时功率数据转换异常", e);
        }
        return new ArrayList<>();
    }

}