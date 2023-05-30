package com.wanda.epc.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program: side-collect-service
 * @description: 24小时功率监测dto对象
 * @author: LianYanFei
 * @create: 2022-08-25 14:54
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "24小时功率监测dto对象")
public class TwentyFourPowerVoDto {

    @ApiModelProperty(value = "表名称")
    private String tableName;

    @ApiModelProperty(value = "查询当前月份时间")
    private String nowDate;
}
