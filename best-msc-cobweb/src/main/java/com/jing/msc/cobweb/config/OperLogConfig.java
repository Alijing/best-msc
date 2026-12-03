package com.jing.msc.cobweb.config;

import com.jing.common.log.oper.spi.OperLogUserProvider;
import com.jing.msc.cobweb.common.UserContext;
import com.jing.msc.cobweb.vo.LoginUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 操作日志相关配置
 */
@Configuration
public class OperLogConfig {

    /**
     * 从登录上下文提供操作人信息
     */
    @Bean
    public OperLogUserProvider operLogUserProvider() {
        return new OperLogUserProvider() {
            @Override
            public Long getUserId() {
                LoginUser user = UserContext.get();
                if (user == null || user.getUserId() == null) {
                    return -999L;
                }
                return user.getUserId();
            }

            @Override
            public String getUsername() {
                LoginUser user = UserContext.get();
                if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
                    return "anonymous";
                }
                return user.getUsername();
            }
        };
    }

}
