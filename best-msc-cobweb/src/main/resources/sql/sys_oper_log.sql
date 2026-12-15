-- 操作日志表（若已存在可跳过）
CREATE TABLE IF NOT EXISTS `sys_oper_log` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `module`         VARCHAR(64)           DEFAULT NULL COMMENT '模块名称',
  `title`          VARCHAR(128)          DEFAULT NULL COMMENT '操作标题',
  `business_type`  INT                   DEFAULT 0 COMMENT '业务类型：0其它 1新增 2修改 3删除 4查询 5导出 6导入',
  `method`         VARCHAR(255)          DEFAULT NULL COMMENT '方法名',
  `request_method` VARCHAR(16)           DEFAULT NULL COMMENT '请求方式',
  `oper_url`       VARCHAR(512)          DEFAULT NULL COMMENT '请求 URL',
  `oper_name`      VARCHAR(64)           DEFAULT NULL COMMENT '操作人账号',
  `user_id`        BIGINT                DEFAULT NULL COMMENT '操作人用户 Id',
  `oper_ip`        VARCHAR(64)           DEFAULT NULL COMMENT '操作 IP',
  `request_param`  TEXT                  DEFAULT NULL COMMENT '请求参数',
  `json_result`    TEXT                  DEFAULT NULL COMMENT '返回结果',
  `status`         TINYINT               DEFAULT 0 COMMENT '状态：0成功 1失败',
  `error_msg`      VARCHAR(2000)         DEFAULT NULL COMMENT '错误信息',
  `cost_time`      BIGINT                DEFAULT NULL COMMENT '耗时（毫秒）',
  `oper_time`      DATETIME              DEFAULT NULL COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_oper_time` (`oper_time`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_module_status` (`module`, `status`),
  KEY `idx_business_type` (`business_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志';
