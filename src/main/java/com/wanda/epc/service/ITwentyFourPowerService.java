package com.wanda.epc.service;

import com.wanda.epc.entity.vo.TwentyFourPowerVo;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 24小时功率监测数据服务
 * @author: LianYanFei
 * @create: 2022-08-25 14:25
 **/
public interface ITwentyFourPowerService {

    /**
     * 查询24小时功率数据
     *
     * @return
     */
    List<TwentyFourPowerVo> getTwentyFourPower();

}