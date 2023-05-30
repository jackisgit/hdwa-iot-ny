package com.wanda.epc.entity.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @program: side-collect-service
 * @description: 子系统概览-能源统计请求对象
 * @author: LianYanFei
 * @create: 2022-08-25 15:04
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "子系统概览-能源统计请求对象")
public class EnergyStatisticalRequest implements Serializable {


    @ApiModelProperty(value = "项目ID")
    private String projectId;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

}
