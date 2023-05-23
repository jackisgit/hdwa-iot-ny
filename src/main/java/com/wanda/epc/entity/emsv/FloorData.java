package com.wanda.epc.entity.emsv;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @program: side-collect-service
 * @description: 楼层数据
 * @author: LianYanFei
 * @create: 2022-08-26 11:12
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "dq_setting_1101050001")
public class FloorData implements Serializable {
    private String id;

    private Integer dataType;

    private Integer dataGroup;

    private String dataGroupName;

    private String parentId;

    private Integer isQuery;

    private String dataSign;

    private String dataName;

    private String dataNowName;

    private String dataFunctionUnit;

    private String dataFunctionUnitName;

    private String dataOrder;
}
