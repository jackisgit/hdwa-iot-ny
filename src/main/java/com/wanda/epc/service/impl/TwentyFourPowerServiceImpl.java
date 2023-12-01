package com.wanda.epc.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.service.ITwentyFourPowerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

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
public class TwentyFourPowerServiceImpl implements ITwentyFourPowerService {

    @Value("${wd.projectId}")
    private String projectId;
    @Value("${totalPowerUrl}")
    private String totalPowerUrl;

    @Override
    public List<TwentyFourPowerVo> getTwentyFourPower() {
        Map<String, Object> ratedDataParamMap = new HashMap<>();
        ratedDataParamMap.put("projectId", projectId);
        String result = HttpRequest.post(totalPowerUrl).form(ratedDataParamMap).execute().body();
        return JSONUtil.toList(result, TwentyFourPowerVo.class);
    }

}