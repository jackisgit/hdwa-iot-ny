package com.wanda.epc.service;

import com.wanda.epc.entity.original.Temperature;

import java.util.List;

/**
 * @author LianYanFei
 * @version 1.0
 * @project side-collect-service
 * @description 环境温度服务
 * @date 2023/2/28 14:24:43
 */
public interface ITemperatureService {

    /**
     * @description 根据楼层查询环境温度
     * @author LianYanFei
     * @date 2023/2/28
     */
    Temperature getTemperatureByFloor(String floor, String type);

    /**
     * @description 新增楼层环境温度
     * @author LianYanFei
     * @date 2023/2/28
     */
    void save(Temperature temperature);

    /**
     * @description 修改楼层环境温度
     * @author LianYanFei
     * @date 2023/3/11
     */
    void update(Temperature temperature);

    /**
     * @description 批量查询 0:环境温度 1:温控点位
     * @author LianYanFei
     * @date 2023/3/11
     */
    List<Temperature> queryList(String type);

}