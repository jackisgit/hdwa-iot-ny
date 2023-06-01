package com.wanda.epc.mapper.emsv;

import com.wanda.epc.entity.emsv.FloorData;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 楼层数据
 * @author: LianYanFei
 * @create: 2022-08-26 11:19
 **/
@Repository
public interface FloorDataMapper {


    /**
     * 查询楼层信息
     *
     * @param dataGroupName
     * @param parentId
     * @return
     */
    List<FloorData> queryFloorData(@Param("dataGroupName") String dataGroupName, @Param("parentId") String parentId);

}