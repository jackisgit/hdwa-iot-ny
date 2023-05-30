package com.wanda.epc.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author LianYanFei
 * @version 1.0
 * @project side-collect-service
 * @description 环境温度vo
 * @date 2023/2/28 14:06:02
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TemperatureVo implements Serializable {

    private String id;

    private String point;

    private String type;

    private String time;

    private String data;

    private int duration;

    private Date creatTime;

    private Date updateTime;
}
