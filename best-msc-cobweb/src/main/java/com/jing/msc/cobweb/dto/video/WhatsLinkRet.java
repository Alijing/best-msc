package com.jing.msc.cobweb.dto.video;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : jing 
 * @since : 2026/10/15 17:06
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "whats link ret")
public class WhatsLinkRet {

    @Schema(description = "链接的内容类型")
    private String type;

    @Schema(description = "与链接对应的内容类型，可能的取值：unknown, folder, video, text, image, audio, archive, font, document。")
    private String file_type;

    @Schema(description = "与链接对应的内容名称")
    private String name;

    @Schema(description = "与该链接对应的内容的总大小")
    private Long size;

    @Schema(description = "与链接对应的包含文件的数量")
    private Integer count;

    @Schema(description = "与链接对应的内容截图列表")
    private List<Screenshot> screenshots;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Schema(description = "与链接对应的内容截图")
    public static class Screenshot {

        @Schema(description = "屏幕截图在内容中的位置。有时此信息不可用，值为0")
        private Integer time;

        @Schema(description = "截图图片的URL")
        private String screenshot;

    }

}
