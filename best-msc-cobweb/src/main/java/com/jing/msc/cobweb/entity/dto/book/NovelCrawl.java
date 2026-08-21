package com.jing.msc.cobweb.entity.dto.book;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing
 * @since : 2025/12/12 14:49
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "视频预览图片采集返回结果")
public class NovelCrawl {

    @Schema(description = "章节名称")
    private String name;

    @Schema(description = "章节地址")
    private String path;

    @Schema(description = "章节内容")
    private List<NovelContent> contents;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Schema(description = "章节内容")
    public static class NovelContent {

        @Schema(description = "章节内容")
        private String content;

    }

}
