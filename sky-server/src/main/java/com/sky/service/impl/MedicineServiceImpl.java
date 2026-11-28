package com.sky.service.impl;

import com.sky.entity.Dish;
import com.sky.mapper.MedicineMapper;
import com.sky.service.MedicineService;
import com.sky.vo.MedicineVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class MedicineServiceImpl implements MedicineService {

    @Autowired
    private MedicineMapper medicineMapper;

    @Override
    public List<MedicineVO> list(Long categoryId, String keyword, Long storeId) {
        return medicineMapper.list(categoryId, keyword, storeId);
    }

    @Override
    public List<MedicineVO> listForAdmin(Long categoryId, String keyword, Long storeId) {
        return medicineMapper.listForAdmin(categoryId, keyword, storeId);
    }

    @Override
    public MedicineVO getById(Long id, Long storeId) {
        return medicineMapper.getById(id, storeId);
    }

    @Override
    public void save(Dish dish) {
        if (dish.getStatus() == null) {
            dish.setStatus(1);
        }
        if (dish.getRxFlag() == null) {
            dish.setRxFlag(0);
        }
        medicineMapper.insert(dish);
        log.info("新增药品：{}，id={}", dish.getName(), dish.getId());
    }

    @Override
    public void update(Dish dish) {
        medicineMapper.update(dish);
        log.info("修改药品：id={}", dish.getId());
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        medicineMapper.updateStatus(id, status);
        log.info("药品上下架：id={}，status={}", id, status);
    }
}
