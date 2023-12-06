package com.wanda.epc.entity.original;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author LianYanFei
 * @version 1.0
 * @project side-collect-service
 * @description 环境温度
 * @date 2023/2/28 14:31:28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Temperature {

    /**
     * 主键
     */
    private String id;

    private String point;

    private String type;

    private String time;

    private Double data;

    private int duration;

    private Date creatTime;

    private Date updateTime;

}
