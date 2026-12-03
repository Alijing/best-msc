package com.jing.common.log.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 操作日志配置
 */
@ConfigurationProperties(prefix = "best.msc.log.oper")
public class OperLogProperties {

    /** 是否启用操作日志持久化 */
    private boolean enabled = true;

    /** 操作日志表名 */
    private String tableName = "sys_oper_log";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

}
