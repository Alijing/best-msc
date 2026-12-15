package com.jing.msc.cobweb.entity.sys;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志表
 *
 * @author jing
 * @since 2026-03-11
 */
@Data
@TableName("sys_oper_log")
@Schema(name = "SysOperLog", title = "操作日志", description = "系统操作日志表")
public class SysOperLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "模块名称")
    @TableField("module")
    private String module;

    @Schema(description = "操作标题")
    @TableField("title")
    private String title;

    @Schema(description = "业务类型：0其它 1新增 2修改 3删除 4查询 5导出 6导入")
    @TableField("business_type")
    private Integer businessType;

    @Schema(description = "方法名")
    @TableField("method")
    private String method;

    @Schema(description = "请求方式")
    @TableField("request_method")
    private String requestMethod;

    @Schema(description = "请求 URL")
    @TableField("oper_url")
    private String operUrl;

    @Schema(description = "操作人账号")
    @TableField("oper_name")
    private String operName;

    @Schema(description = "操作人用户 Id")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "操作 IP")
    @TableField("oper_ip")
    private String operIp;

    @Schema(description = "请求参数")
    @TableField("request_param")
    private String requestParam;

    @Schema(description = "返回结果")
    @TableField("json_result")
    private String jsonResult;

    @Schema(description = "状态：0成功 1失败")
    @TableField("status")
    private Integer status;

    @Schema(description = "错误信息")
    @TableField("error_msg")
    private String errorMsg;

    @Schema(description = "耗时（毫秒）")
    @TableField("cost_time")
    private Long costTime;

    @Schema(description = "操作时间")
    @TableField("oper_time")
    private LocalDateTime operTime;

}
