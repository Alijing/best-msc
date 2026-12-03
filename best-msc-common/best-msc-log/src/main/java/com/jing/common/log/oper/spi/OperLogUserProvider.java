package com.jing.common.log.oper.spi;

/**
 * 当前操作人信息提供者，业务侧可覆盖
 */
public interface OperLogUserProvider {

    /**
     * 用户 ID
     */
    Long getUserId();

    /**
     * 用户名
     */
    String getUsername();

    /**
     * 匿名默认实现
     */
    static OperLogUserProvider anonymous() {
        return new OperLogUserProvider() {
            @Override
            public Long getUserId() {
                return -999L;
            }

            @Override
            public String getUsername() {
                return "anonymous";
            }
        };
    }

}
