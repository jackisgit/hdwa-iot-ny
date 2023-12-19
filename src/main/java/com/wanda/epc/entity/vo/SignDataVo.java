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
public class SignDataVo {

    private String dataSign;

    private double data;

    private Date receivetime;
}
