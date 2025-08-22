package com.wanda.epc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
@TableName(value = "TB_SAMPLE5MIN_EXT")
public class TB_SAMPLE5MIN_EXT {

    /**
     * 主键
     */
    @TableId(value = "SAMPLENO", type = IdType.AUTO)
    private Integer sampleNo;

    @TableField(value = "TABLENO")
    private Integer tableNo;

    @TableField(value = "RECORDNO")
    private Integer recordNo;

    @TableField(value = "DEVICEID")
    private Integer deviceId;

    @TableField(value = "SAMPLETABLE_NAME")
    private String sampleTableName;

    @TableField(value = "COLUMNNAME")
    private String columnName;

    @TableField(value = "SAMPLETYPE")
    private Integer sampleType;

}
