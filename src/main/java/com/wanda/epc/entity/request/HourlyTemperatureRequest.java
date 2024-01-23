package com.wanda.epc.entity.request;

import lombok.Data;

/**
 * @author LianYanFei
 * @version 1.0
 * @project side-collect-service
 * @description 24小时楼层温度数据请求参数
 * @date 2023/2/19 17:42:54
 */
@Data
public class HourlyTemperatureRequest {

    private String floor;

    private String floorId;

    private String projectId;
}
