package com.sky.service;

import com.sky.vo.MyVoucherVO;
import com.sky.vo.VoucherVO;

import java.util.List;

public interface VoucherService {

    /** C 端：可领取的券 */
    List<VoucherVO> list();

    /** B 端：全部券 */
    List<VoucherVO> listAll();

    void updateStatus(Long id, Integer status);

    /**
     * 我的券
     * @param status 0 未使用 1 已使用 2 已过期，null 查全部
     */
    List<MyVoucherVO> my(Long userId, Integer status);
}
