package com.wanda.epc.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @program: side-collect-service
 * @description: 楼层数据响应对象
 * @author: LianYanFei
 * @create: 2022-08-26 11:21
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TemperatureControlVo {

    private String floorName;

    private Double dataSign;

    private int time;

    //0:白色 1：黄色 2：红色
    private int colour;

    private String location;

    private Date receivetime;
}
