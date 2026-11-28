package com.sky.mapper;

import com.sky.vo.StoreVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StoreMapper {

    @Select("select id, name, address, longitude, latitude, phone, " +
            "open_time, close_time, status from store where status = 1 order by id")
    List<StoreVO> list();
}