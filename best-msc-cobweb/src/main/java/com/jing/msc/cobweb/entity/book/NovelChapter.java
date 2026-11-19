package com.jing.msc.cobweb.entity.book;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.entity
 * @date : 2021/11/11 17:45
 * @description :
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("novel_chapter")
public class NovelChapter implements Serializable {

    private static final long serialVersionUID = -3196848468316883858L;
    /**
     * 主键Id
     */
    private Long id;
    /**
     * 章节名称
     */
    private String name;
    /**
     * 章节路径
     */
    private String path;
    /**
     * 所属小说
     */
    private Long novelId;
    /**
     * 章节内容状态 0：未拉取，1：已拉取
     */
    private Integer status;
    /**
     * 内容 css 样式
     */
    private String contentStyle;
    /**
     * 创建时间
     */
    private String createTime;
    /**
     * 更新时间
     */
    private String modifyTime;

    public NovelChapter(Long id, String name, String path, Long novelId, String contentStyle) {
        this.id = id;
        this.name = name;
        this.path = path;
        this.novelId = novelId;
        this.contentStyle = contentStyle;
    }

}
