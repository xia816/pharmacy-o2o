package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.entity.Prescription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PrescriptionMapper {

    void insert(Prescription prescription);

    Prescription getById(@Param("id") Long id);

    Page<Prescription> list(@Param("status") Integer status);

    void audit(@Param("id") Long id,
               @Param("status") Integer status,
               @Param("auditRemark") String auditRemark,
               @Param("auditorId") Long auditorId);
}
