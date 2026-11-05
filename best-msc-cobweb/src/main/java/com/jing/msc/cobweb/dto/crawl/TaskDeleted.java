package com.jing.msc.cobweb.dto.crawl;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing 
 * @since : 2026/10/22 14:57
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "任务删除")
public class TaskDeleted {

    @Schema(description = "是否删除成功")
    private Boolean ok;

}
