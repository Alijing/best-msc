package com.jing.msc.cobweb.dto.crawl;

import com.jing.msc.cobweb.enums.crawl.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing 
 * @since : 2026/10/22 11:25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "任务创建响应参数")
public class TaskCreatedResponse {

    @Schema(description = "任务ID")
    private String taskId;

    /**
     * 任务状态，{@link TaskStatus}
     */
    @Schema(description = "任务状态，pending（已创建，尚未开始）, running（正在执行）, completed（完成）, failed（失败）")
    private String status;

}
