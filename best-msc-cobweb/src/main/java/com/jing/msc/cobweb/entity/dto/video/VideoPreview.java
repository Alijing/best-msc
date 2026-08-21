package com.jing.msc.cobweb.entity.dto.video;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing
 * @since : 2025/12/10 16:29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "视频预览图片采集返回结果")
public class VideoPreview {

    @Schema(description = "视频预览图片")
    private List<VideoPreviewImage> videoPreview;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Schema(description = "视频预览图片")
    public static class VideoPreviewImage {

        @Schema(description = "图片地址")
        private String imageUrls;

    }

}
