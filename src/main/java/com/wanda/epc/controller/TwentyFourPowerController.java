package com.wanda.epc.controller;

import com.alibaba.fastjson.JSONObject;
import com.wanda.epc.common.api.Result;
import com.wanda.epc.entity.request.TwentyFourPowerRequest;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.service.ITwentyFourPowerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 24小时功率web
 * @author: LianYanFei
 * @create: 2022-08-25 15:19
 **/
@RestController
@RequestMapping("/side/power")
public class TwentyFourPowerController {

    @Autowired
    private ITwentyFourPowerService twentyFourPowerService;


    @Value("${power.tableSuffix}")
    private String tableSuffix;

    @PostMapping("/queryTwentyFourPower")
    private Result<JSONObject> queryTwentyFourPower() {
        List<TwentyFourPowerVo> twentyFourPower = twentyFourPowerService.getTwentyFourPower();
        JSONObject result = new JSONObject();
        result.put("twentyFourPower",twentyFourPower);
        result.put("type",tableSuffix);
        return Result.data(result);
    }

}