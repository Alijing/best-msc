package com.jing.common.log.oper.annotation;

/**
 * 操作类型
 */
public enum OperType {

    /** 其它 */
    OTHER(0),

    /** 新增 */
    INSERT(1),

    /** 修改 */
    UPDATE(2),

    /** 删除 */
    DELETE(3),

    /** 查询 */
    QUERY(4),

    /** 导出 */
    EXPORT(5),

    /** 导入 */
    IMPORT(6);

    private final int code;

    OperType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

}
