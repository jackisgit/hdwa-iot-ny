package com.wanda.epc.entity.vo;

import lombok.Data;

import java.util.Date;

/**
 * (实际) 仪表统计数据
 */
@Data
public class StatData {

    private String buildingSign;

    private String sign;

    private Integer funcId;

    private Integer timeType;

    private Integer valueType;

    private Date countTime;

    private Date receiveTime;

    private Integer dataCount;

    private Double data;
}
