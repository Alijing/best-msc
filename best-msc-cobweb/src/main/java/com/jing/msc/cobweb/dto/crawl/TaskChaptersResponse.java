package com.jing.msc.cobweb.dto.crawl;

import com.jing.msc.cobweb.enums.crawl.TaskStage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing 
 * @since : 2026/10/22 14:00
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "小说章节任务响应")
public class TaskChaptersResponse {

    @Schema(description = "任务ID")
    private String taskId;

    @Schema(description = "任务状态")
    private String status;

    /**
     * 任务阶段，{@link TaskStage}
     */
    @Schema(description = "任务阶段")
    private String stage;

    @Schema(description = "总章节数")
    private Integer total;

    @Schema(description = "偏移量")
    private Integer offset;

    @Schema(description = "每页章节数")
    private Integer limit;

    @Schema(description = "是否包含章节内容")
    private Boolean withContent;

    @Schema(description = "章节列表")
    private List<ChapterItem> chapters;

}
