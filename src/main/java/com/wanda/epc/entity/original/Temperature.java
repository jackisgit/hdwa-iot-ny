package com.wanda.epc.entity.original;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName(value = "temperature")
public class Temperature {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    private String point;

    private String type;

    private String time;

    private Double data;

    private int duration;

    private Date creatTime;

    private Date updateTime;

}
