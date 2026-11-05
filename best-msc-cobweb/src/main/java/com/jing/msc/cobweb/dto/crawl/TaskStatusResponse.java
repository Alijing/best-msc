package com.jing.msc.cobweb.dto.crawl;

import com.jing.msc.cobweb.enums.crawl.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing 
 * @since : 2026/10/22 11:44
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "任务状态响应")
public class TaskStatusResponse {

    @Schema(description = "任务ID")
    private String taskId;

    /**
     * 任务状态，{@link TaskStatus}
     */
    @Schema(description = "任务状态")
    private String status;

    @Schema(description = "任务阶段")
    private String stage;

    @Schema(description = "当前页")
    private Integer currentPage;

    @Schema(description = "当前章")
    private Integer currentChapter;

    @Schema(description = "总章节数")
    private Integer totalChapters;

    @Schema(description = "章节数")
    private Integer chapterCount;

    @Schema(description = "已爬取页数")
    private Integer pagesCrawled;

    @Schema(description = "错误信息")
    private String error;

    @Schema(description = "结果是否可用")
    private Boolean resultAvailable;

}
