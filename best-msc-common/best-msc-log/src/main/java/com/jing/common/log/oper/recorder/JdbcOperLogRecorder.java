package com.jing.common.log.oper.recorder;

import com.jing.common.log.oper.model.OperLogRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

/**
 * 基于 JdbcTemplate 的默认操作日志落库实现
 */
public class JdbcOperLogRecorder implements OperLogRecorder {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final JdbcTemplate jdbcTemplate;

    /** 表名 */
    private final String tableName;

    public JdbcOperLogRecorder(DataSource dataSource, String tableName) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
        this.tableName = tableName;
    }

    @Override
    public void record(OperLogRecord record) {
        String sql = """
                INSERT INTO %s (
                    module, title, business_type, method, request_method, oper_url,
                    oper_name, user_id, oper_ip, request_param, json_result,
                    status, error_msg, cost_time, oper_time
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.formatted(tableName);
        try {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                int index = 1;
                ps.setString(index++, record.module());
                ps.setString(index++, record.title());
                setInteger(ps, index++, record.businessType());
                ps.setString(index++, record.method());
                ps.setString(index++, record.requestMethod());
                ps.setString(index++, record.operUrl());
                ps.setString(index++, record.operName());
                setLong(ps, index++, record.userId());
                ps.setString(index++, record.operIp());
                ps.setString(index++, record.requestParam());
                ps.setString(index++, record.jsonResult());
                setInteger(ps, index++, record.status());
                ps.setString(index++, record.errorMsg());
                setLong(ps, index++, record.costTime());
                if (record.operTime() == null) {
                    ps.setTimestamp(index, new Timestamp(System.currentTimeMillis()));
                } else {
                    ps.setTimestamp(index, Timestamp.valueOf(record.operTime()));
                }
                return ps;
            }, keyHolder);
            Number key = keyHolder.getKey();
            if (logger.isDebugEnabled() && key != null) {
                logger.debug("操作日志已保存, id={}, title={}", key.longValue(), record.title());
            }
        } catch (Exception ex) {
            // 落库失败不影响主流程
            logger.error("保存操作日志失败: {}", ex.getMessage(), ex);
        }
    }

    private void setInteger(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private void setLong(PreparedStatement ps, int index, Long value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.BIGINT);
        } else {
            ps.setLong(index, value);
        }
    }

}
