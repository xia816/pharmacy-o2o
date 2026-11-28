package com.sky.service;

import com.sky.entity.Dish;
import com.sky.vo.MedicineVO;

import java.util.List;

public interface MedicineService {

    List<MedicineVO> list(Long categoryId, String keyword, Long storeId);

    List<MedicineVO> listForAdmin(Long categoryId, String keyword, Long storeId);

    MedicineVO getById(Long id, Long storeId);

    void save(Dish dish);

    void update(Dish dish);

    void updateStatus(Long id, Integer status);
}
