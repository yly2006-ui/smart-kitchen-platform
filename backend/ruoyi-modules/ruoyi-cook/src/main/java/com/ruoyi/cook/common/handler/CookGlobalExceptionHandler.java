package com.ruoyi.cook.common.handler;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.exception.auth.NotLoginException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(basePackages = {
        "com.ruoyi.cook.search",
        "com.ruoyi.cook.message",
        "com.ruoyi.cook.interaction",
        "com.ruoyi.cook.group",
        "com.ruoyi.cook.community",
        "com.ruoyi.cook.recipe",
        "com.ruoyi.cook.operation"
})
public class CookGlobalExceptionHandler
{
    private static final Logger log = LoggerFactory.getLogger(CookGlobalExceptionHandler.class);

    @ExceptionHandler(ServiceException.class)
    public R<Void> handleServiceException(ServiceException e, HttpServletRequest request)
    {
        log.error("业务异常 '{}': {}", request.getRequestURI(), e.getMessage());
        return R.fail(e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public R<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException e, HttpServletRequest request)
    {
        log.error("请求体解析失败 '{}': {}", request.getRequestURI(), e.getMessage());
        return R.fail("请求体格式错误或缺少必要参数");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public R<Void> handleMissingParam(MissingServletRequestParameterException e, HttpServletRequest request)
    {
        log.error("缺少请求参数 '{}': {}", request.getRequestURI(), e.getMessage());
        return R.fail("缺少必要参数: " + e.getParameterName());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public R<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e, HttpServletRequest request)
    {
        log.error("参数类型不匹配 '{}': {}", request.getRequestURI(), e.getMessage());
        return R.fail("参数 " + e.getName() + " 类型不匹配");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public R<Void> handleConstraintViolation(ConstraintViolationException e, HttpServletRequest request)
    {
        log.error("参数校验失败 '{}': {}", request.getRequestURI(), e.getMessage());
        return R.fail(e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleValidation(MethodArgumentNotValidException e, HttpServletRequest request)
    {
        log.error("参数校验失败 '{}': {}", request.getRequestURI(), e.getMessage());
        String msg = e.getBindingResult().getFieldError() != null
                ? e.getBindingResult().getFieldError().getDefaultMessage()
                : "参数校验失败";
        return R.fail(msg);
    }

    @ExceptionHandler(BindException.class)
    public R<Void> handleBind(BindException e, HttpServletRequest request)
    {
        log.error("参数绑定失败 '{}': {}", request.getRequestURI(), e.getMessage());
        String msg = e.getAllErrors().isEmpty() ? "参数绑定失败" : e.getAllErrors().get(0).getDefaultMessage();
        return R.fail(msg);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public R<Void> handleIllegalArgument(IllegalArgumentException e, HttpServletRequest request)
    {
        log.error("非法参数 '{}': {}", request.getRequestURI(), e.getMessage());
        return R.fail(e.getMessage());
    }

    @ExceptionHandler(NotLoginException.class)
    public R<Void> handleNotLogin(NotLoginException e, HttpServletRequest request)
    {
        log.warn("未登录/令牌失效 '{}': {}", request.getRequestURI(), e.getMessage());
        return R.fail(401, e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public R<Void> handleRuntime(RuntimeException e, HttpServletRequest request)
    {
        log.error("运行时异常 '{}': {}", request.getRequestURI(), e);
        return R.fail("服务器内部错误");
    }

    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e, HttpServletRequest request)
    {
        log.error("系统异常 '{}': {}", request.getRequestURI(), e);
        return R.fail("服务器内部错误");
    }
}
