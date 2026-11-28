package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器，处理项目中抛出的业务异常
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex){
        log.error("异常信息：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 捕获数据库唯一索引冲突，例如新增员工时用户名重复
     * 触发场景：insert into employee ... 违反 idx_username 唯一索引（MySQL 错误码 1062）
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(DuplicateKeyException ex){
        // 原始消息形如：Duplicate entry 'Tom' for key 'employee.idx_username'
        String message = ex.getMostSpecificCause().getMessage();
        log.error("数据库唯一索引冲突：{}", message);
        if (message != null && message.contains("Duplicate entry")) {
            int start = message.indexOf('\'');
            int end = message.indexOf('\'', start + 1);
            String value = (start >= 0 && end > start) ? message.substring(start + 1, end) : "";
            return Result.error(value + MessageConstant.ALREADY_EXISTS);
        }
        return Result.error(MessageConstant.UNKNOWN_ERROR);
    }
}
