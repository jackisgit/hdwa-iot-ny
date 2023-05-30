package com.wanda.epc.common.api;

/**
 * 返回码接口
 *
 * @Author LianYanFei
 * @Date 上午11:30 2022/8/25
 **/
public interface IResultCode {

    /**
     * 返回码
     *
     * @return int
     */
    int getCode();

    /**
     * 返回消息
     *
     * @return String
     */
    String getMsg();

}