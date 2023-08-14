package com.wanda.epc.entity.vo;

import lombok.Data;

/**
 * @author LianYanFei
 * @version 1.0
 * @project side-collect-service
 * @description 24小时温度数据
 * @date 2023/2/19 17:37:07
 */
@Data
public class HourlyTemperatureVo {

    private String time;

    private Double signData;

}