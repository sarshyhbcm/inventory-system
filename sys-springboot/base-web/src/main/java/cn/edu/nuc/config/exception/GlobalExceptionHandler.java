package cn.edu.nuc.config.exception;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：把业务校验抛出的异常转成友好的 JSON 提示
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResultVo handleRuntimeException(RuntimeException e) {
        return ResultUtils.error(e.getMessage());
    }
}
