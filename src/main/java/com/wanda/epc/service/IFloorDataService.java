package com.wanda.epc.service;

import com.wanda.epc.entity.vo.SignDataVo;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 子系统概览-温控点位服务
 * @author: LianYanFei
 * @create: 2022-08-26 11:18
 **/
public interface IFloorDataService {


    /**
     * 查询楼层数据
     *
     * @return
     */
    List<SignDataVo> getFloorData();

}