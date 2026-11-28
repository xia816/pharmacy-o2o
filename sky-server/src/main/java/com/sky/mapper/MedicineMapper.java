package com.sky.mapper;

import com.sky.entity.Dish;
import com.sky.vo.MedicineVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MedicineMapper {

    List<MedicineVO> list(@Param("categoryId") Long categoryId,
                          @Param("keyword") String keyword,
                          @Param("storeId") Long storeId);

    List<MedicineVO> listForAdmin(@Param("categoryId") Long categoryId,
                                  @Param("keyword") String keyword,
                                  @Param("storeId") Long storeId);

    MedicineVO getById(@Param("id") Long id, @Param("storeId") Long storeId);

    /**
     * AI 客服药品检索：从问句切出候选词，任一命中药名即算匹配
     * 用候选词而不是整句，才能处理「阿莫西林怎么吃」→「阿莫西林胶囊」
     */
    MedicineVO findByTokens(@Param("tokens") java.util.List<String> tokens);

    /** 问句里出现了完整药名，优先用它 */
    MedicineVO findByExactName(@Param("q") String question);

    /** 某分类下有多少药品（删除分类前校验用） */
    int countByCategoryId(@Param("categoryId") Long categoryId);

    void insert(Dish dish);

    void update(Dish dish);

    void updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
