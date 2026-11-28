package com.sky.service.impl;

import com.sky.mapper.StoreMapper;
import com.sky.service.StoreService;
import com.sky.vo.StoreVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StoreServiceImpl implements StoreService {

    @Autowired
    private StoreMapper storeMapper;

    @Override
    public List<StoreVO> list() {
        return storeMapper.list();
    }
}