package com.book.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<Void> handleData(DataIntegrityViolationException e) {
        log.error("数据库约束异常", e);
        return Result.fail(400, "操作被数据库约束拒绝：用户不存在，或该书已被借阅无法删除");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgument(IllegalArgumentException e) {
        // 参数校验失败属于用户输入问题，返回 400 而不是 500
        String msg = e.getMessage() == null ? "参数不合法" : e.getMessage();
        return Result.fail(400, msg);
    }

    @ExceptionHandler(RuntimeException.class)
    public Result<Void> handleRuntime(RuntimeException e) {
        log.error("业务异常", e);
        String msg = e.getMessage() == null ? "服务器内部错误" : e.getMessage();
        return Result.fail(500, msg);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception e) {
        log.error("未捕获异常", e);
        return Result.fail(500, "服务器内部错误");
    }
}
