package com.wanda.epc.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program: side-collect-service
 * @description: 能耗统计dto
 * @author: LianYanFei
 * @create: 2022-08-25 18:44
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "能源统计dto对象")
public class EnergyStatisticalDto {

    @ApiModelProperty(value = "表名称")
    private String tableName;
}
