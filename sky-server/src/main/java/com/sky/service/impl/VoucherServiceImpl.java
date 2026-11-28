package com.sky.service.impl;

import com.sky.mapper.VoucherMapper;
import com.sky.mapper.VoucherOrderMapper;
import com.sky.service.VoucherService;
import com.sky.vo.MyVoucherVO;
import com.sky.vo.VoucherVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class VoucherServiceImpl implements VoucherService {

    @Autowired
    private VoucherMapper voucherMapper;

    @Autowired
    private VoucherOrderMapper voucherOrderMapper;

    @Override
    public List<VoucherVO> list() {
        return voucherMapper.list();
    }

    @Override
    public List<VoucherVO> listAll() {
        return voucherMapper.listAll();
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        voucherMapper.updateStatus(id, status);
        log.info("优惠券上下架：id={}，status={}", id, status);
    }

    @Override
    public List<MyVoucherVO> my(Long userId, Integer status) {
        List<MyVoucherVO> list = voucherOrderMapper.listByUser(userId);
        LocalDateTime now = LocalDateTime.now();

        List<MyVoucherVO> result = new ArrayList<>();
        for (MyVoucherVO vo : list) {
            // 未使用但已过期的，实时算成「已过期」，不依赖定时任务改库
            if (Integer.valueOf(0).equals(vo.getStatus())
                    && vo.getEndTime() != null
                    && vo.getEndTime().isBefore(now)) {
                vo.setStatus(2);
            }
            if (status == null || status.equals(vo.getStatus())) {
                result.add(vo);
            }
        }
        return result;
    }
}
