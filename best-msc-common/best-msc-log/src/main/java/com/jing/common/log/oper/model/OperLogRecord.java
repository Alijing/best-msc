package com.jing.common.log.oper.model;

import java.time.LocalDateTime;

/**
 * 操作日志记录（不可变快照）
 */
public record OperLogRecord(
        Long id,
        String module,
        String title,
        Integer businessType,
        String method,
        String requestMethod,
        String operUrl,
        String operName,
        Long userId,
        String operIp,
        String requestParam,
        String jsonResult,
        Integer status,
        String errorMsg,
        Long costTime,
        LocalDateTime operTime
) {

    /**
     * 创建可变构建器，便于切面分步组装
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 操作日志可变构建器
     */
    public static final class Builder {

        private Long id;
        private String module;
        private String title;
        private Integer businessType;
        private String method;
        private String requestMethod;
        private String operUrl;
        private String operName;
        private Long userId;
        private String operIp;
        private String requestParam;
        private String jsonResult;
        private Integer status;
        private String errorMsg;
        private Long costTime;
        private LocalDateTime operTime;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder module(String module) {
            this.module = module;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder businessType(Integer businessType) {
            this.businessType = businessType;
            return this;
        }

        public Builder method(String method) {
            this.method = method;
            return this;
        }

        public Builder requestMethod(String requestMethod) {
            this.requestMethod = requestMethod;
            return this;
        }

        public Builder operUrl(String operUrl) {
            this.operUrl = operUrl;
            return this;
        }

        public Builder operName(String operName) {
            this.operName = operName;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder operIp(String operIp) {
            this.operIp = operIp;
            return this;
        }

        public Builder requestParam(String requestParam) {
            this.requestParam = requestParam;
            return this;
        }

        public Builder jsonResult(String jsonResult) {
            this.jsonResult = jsonResult;
            return this;
        }

        public Builder status(Integer status) {
            this.status = status;
            return this;
        }

        public Builder errorMsg(String errorMsg) {
            this.errorMsg = errorMsg;
            return this;
        }

        public Builder costTime(Long costTime) {
            this.costTime = costTime;
            return this;
        }

        public Builder operTime(LocalDateTime operTime) {
            this.operTime = operTime;
            return this;
        }

        /**
         * 构建不可变日志快照
         */
        public OperLogRecord build() {
            return new OperLogRecord(
                    id, module, title, businessType, method, requestMethod, operUrl,
                    operName, userId, operIp, requestParam, jsonResult,
                    status, errorMsg, costTime, operTime
            );
        }
    }

}
