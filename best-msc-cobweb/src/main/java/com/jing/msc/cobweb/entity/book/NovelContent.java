package com.jing.msc.cobweb.entity.book;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.entity
 * @date : 2021/11/12 14:50
 * @description :
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "小说内容实体类")
@TableName(value = "NOVEL_CONTENT")
public class NovelContent {
    /**
     * 主键Id
     */
    private Long id;
    /**
     * 章节Id
     */
    private Long chapterId;
    /**
     * 章节内容
     */
    private String content;
    /**
     * 创建时间
     */
    private String createTime;
    /**
     * 更新时间
     */
    private String modifyTime;


    public NovelContent(Long chapterId, String content) {
        this.chapterId = chapterId;
        this.content = content;
    }

}
