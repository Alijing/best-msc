package com.jing.common.log.config;

import com.jing.common.log.oper.aspect.OperLogAspect;
import com.jing.common.log.oper.event.OperLogListener;
import com.jing.common.log.oper.recorder.JdbcOperLogRecorder;
import com.jing.common.log.oper.recorder.OperLogRecorder;
import com.jing.common.log.oper.spi.OperLogUserProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableAsync;

import javax.sql.DataSource;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * 操作日志自动配置
 */
@AutoConfiguration
@EnableAsync
@EnableConfigurationProperties(OperLogProperties.class)
@ConditionalOnProperty(prefix = "best.msc.log.oper", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OperLogAutoConfiguration {

    /**
     * 默认匿名操作人，业务可覆盖
     */
    @Bean
    @ConditionalOnMissingBean(OperLogUserProvider.class)
    public OperLogUserProvider operLogUserProvider() {
        return OperLogUserProvider.anonymous();
    }

    /**
     * 操作日志切面
     */
    @Bean
    @ConditionalOnMissingBean(OperLogAspect.class)
    public OperLogAspect operLogAspect(ApplicationEventPublisher eventPublisher, OperLogUserProvider userProvider) {
        return new OperLogAspect(eventPublisher, userProvider);
    }

    /**
     * 存在数据源且 classpath 有 JdbcTemplate 时启用默认落库
     */
    @Bean
    @ConditionalOnMissingBean(OperLogRecorder.class)
    @ConditionalOnClass(JdbcTemplate.class)
    @ConditionalOnBean(DataSource.class)
    public OperLogRecorder operLogRecorder(DataSource dataSource, OperLogProperties properties) {
        return new JdbcOperLogRecorder(dataSource, properties.getTableName());
    }

    /**
     * 异步监听落库
     */
    @Bean
    @ConditionalOnMissingBean(OperLogListener.class)
    public OperLogListener operLogListener(ObjectProvider<OperLogRecorder> recorderProvider) {
        return new OperLogListener(recorderProvider);
    }

    /**
     * 操作日志虚拟线程执行器（I/O 落库）
     */
    @Bean(name = "operLogExecutor")
    @ConditionalOnMissingBean(name = "operLogExecutor")
    public Executor operLogExecutor() {
        return Executors.newThreadPerTaskExecutor(
                Thread.ofVirtual().name("oper-log-", 0).factory()
        );
    }

}
