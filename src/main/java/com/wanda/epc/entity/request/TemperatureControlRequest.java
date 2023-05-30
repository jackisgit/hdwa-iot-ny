package com.wanda.epc.entity.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @program: side-collect-service
 * @description: 子系统概览-温控点位请求对象
 * @author: LianYanFei
 * @create: 2022-08-25 15:04
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "子系统概览-温控点位请求对象")
public class TemperatureControlRequest implements Serializable {


    @ApiModelProperty(value = "项目ID")
    private String projectId;
}
