package com.wanda.epc.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @program: side-collect-service
 * @description: 能源统计响应对象
 * @author: LianYanFei
 * @create: 2022-08-25 14:33
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "24小时功率监测响应对象")
public class EnergyStatisticalVo {

    @ApiModelProperty(value = "日能耗定额")
    private BigDecimal dayQuota;

//    @ApiModelProperty(value = "周能耗定额")
//    private BigDecimal weekQuota;

    @ApiModelProperty(value = "月能耗定额")
    private BigDecimal monthQuota;

    @ApiModelProperty(value = "年能耗定额")
    private BigDecimal yearQuota;

    @ApiModelProperty(value = "日实际能耗")
    private BigDecimal day;

//    @ApiModelProperty(value = "周实际能耗")
//    private BigDecimal week;

    @ApiModelProperty(value = "月实际能耗")
    private BigDecimal month;

    @ApiModelProperty(value = "年实际能耗")
    private BigDecimal year;

    @ApiModelProperty(value = "去年实际能耗")
    private BigDecimal lastYear;

    @ApiModelProperty(value = "日能耗使用率")
    private BigDecimal dayUsage;

//    @ApiModelProperty(value = "周能耗使用率")
//    private BigDecimal weekUsage;

    @ApiModelProperty(value = "月能耗使用率")
    private BigDecimal monthUsage;

    @ApiModelProperty(value = "年能耗使用率")
    private BigDecimal yearUsage;

    @ApiModelProperty(value = "实际使用能耗（当月每日能耗）")
    private List<TwentyFourPowerVo> actualUsageList;

}