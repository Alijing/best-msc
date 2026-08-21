package com.jing.msc.cobweb.exception;

import com.jing.msc.cobweb.common.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * <p>
 * 统一捕获 Controller 层抛出的异常，并转换为 {@link R} 格式返回给前端。
 * <p>
 * 处理范围：
 * <ul>
 *   <li>{@link com.jing.msc.cobweb.common.BizException}           业务异常</li>
 *   <li>{@link MethodArgumentNotValidException}    @Valid 校验失败（@RequestBody）</li>
 *   <li>{@link org.springframework.validation.BindException}       表单绑定校验失败</li>
 *   <li>{@link MissingServletRequestParameterException}            缺少必填参数</li>
 *   <li>{@link MethodArgumentTypeMismatchException}                参数类型错误</li>
 *   <li>{@link org.springframework.web.HttpMessageNotReadableException} 请求体格式错误</li>
 *   <li>{@link Exception}                                         其他未捕获异常（兜底）</li>
 * </ul>
 *
 * @author jing
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ============== 业务异常 ==============

    /**
     * 业务异常：由 Service / Controller 主动抛出的可预期错误
     */
    @ExceptionHandler(com.jing.msc.cobweb.common.BizException.class)
    public R<Object> handleBizException(com.jing.msc.cobweb.common.BizException e) {
        log.warn("业务异常：code={}, msg={}", e.getCode(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    // ============== 参数校验异常 ==============

    /**
     * @RequestBody 参数校验失败（如 @Valid 修饰的请求体）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Object> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String msg = extractFieldErrorMessage(e.getBindingResult().getFieldErrors());
        log.warn("参数校验失败：{}", msg);
        return R.fail(R.CODE_BAD_REQUEST, msg);
    }

    /**
     * 表单绑定 / @ModelAttribute 校验失败
     */
    @ExceptionHandler(org.springframework.validation.BindException.class)
    public R<Object> handleBindException(org.springframework.validation.BindException e) {
        String msg = extractFieldErrorMessage(e.getBindingResult().getFieldErrors());
        log.warn("表单校验失败：{}", msg);
        return R.fail(R.CODE_BAD_REQUEST, msg);
    }

    /**
     * 缺少必填的 @RequestParam 参数
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public R<Object> handleMissingServletRequestParameterException(MissingServletRequestParameterException e) {
        String msg = "缺少必填参数：" + e.getParameterName();
        log.warn(msg);
        return R.fail(R.CODE_BAD_REQUEST, msg);
    }

    /**
     * 参数类型转换失败（如路径变量传错类型）
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public R<Object> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        String msg = "参数类型错误：" + e.getName();
        log.warn(msg);
        return R.fail(R.CODE_BAD_REQUEST, msg);
    }

    /**
     * 请求体格式错误（JSON 解析失败、请求体为空等）
     */
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public R<Object> handleHttpMessageNotReadableException(org.springframework.http.converter.HttpMessageNotReadableException e) {
        log.warn("请求体解析失败：{}", e.getMessage());
        return R.fail(R.CODE_BAD_REQUEST, "请求体格式错误");
    }

    /**
     * 请求方法不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public R<Object> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        log.warn("请求方法不支持：{}", e.getMessage());
        return R.fail(HttpStatus.METHOD_NOT_ALLOWED.value(), "请求方法不支持");
    }

    // ============== 数据库异常 ==============

    /**
     * SQL 唯一键冲突（如插入重复数据）
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public R<Object> handleDuplicateKeyException(DuplicateKeyException e) {
        log.warn("数据重复：{}", e.getMessage());
        return R.fail(R.CODE_BIZ_ERROR, "数据已存在，请勿重复添加");
    }

    /**
     * SQL 语法错误
     */
    @ExceptionHandler(BadSqlGrammarException.class)
    public R<Object> handleBadSqlGrammarException(BadSqlGrammarException e) {
        log.error("SQL 语法错误", e);
        return R.fail(R.CODE_SERVER_ERROR, "数据库操作异常");
    }

    /**
     * 数据完整性违规（如外键约束失败）
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public R<Object> handleDataIntegrityViolationException(DataIntegrityViolationException e) {
        log.warn("数据完整性违规：{}", e.getMessage());
        return R.fail(R.CODE_BIZ_ERROR, "数据完整性违规，请检查关联数据");
    }

    /**
     * Spring DAO 数据访问异常
     */
    @ExceptionHandler(DataAccessException.class)
    public R<Object> handleDataAccessException(DataAccessException e) {
        log.error("数据访问异常", e);
        return R.fail(R.CODE_SERVER_ERROR, "数据库操作异常");
    }

    /**
     * SQL 执行异常
     */
    @ExceptionHandler(SQLException.class)
    public R<Object> handleSqlException(SQLException e) {
        log.error("SQL 执行异常", e);
        return R.fail(R.CODE_SERVER_ERROR, "数据库操作异常");
    }

    // ============== 兜底异常 ==============

    /**
     * 未捕获的系统异常：记录完整堆栈信息，返回友好提示
     */
    @ExceptionHandler(Exception.class)
    public R<Object> handleException(Exception e) {
        log.error("系统异常", e);
        return R.fail(R.CODE_SERVER_ERROR, "系统异常，请联系管理员");
    }

    // ============== 工具方法 ==============

    /**
     * 拼接字段校验错误信息（多个错误用中文分号分隔）
     */
    private String extractFieldErrorMessage(List<FieldError> fieldErrors) {
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            return "参数校验失败";
        }
        return fieldErrors.stream()
                .map(fe -> fe.getField() + " " + fe.getDefaultMessage())
                .collect(Collectors.joining("；"));
    }
}
