package com.jing.msc.cobweb.service.book;


import com.baomidou.mybatisplus.spring.service.IService;
import com.jing.common.core.base.R;
import com.jing.msc.cobweb.dto.crawl.ChapterItem;
import com.jing.msc.cobweb.entity.book.Novel;
import com.jing.msc.cobweb.vo.NovelVo;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.service
 * @date : 2021/11/11 16:50
 * @description :
 */
public interface NovelService extends IService<Novel> {

    /**
     * 通过 小说信息查询 小说列表
     *
     * @param novel novel
     * @return 小说列表
     * @author jing
     * @date 2022/4/21 15:16
     */
    R novels(NovelVo novel);

    /**
     * 通过 id 批量删除
     *
     * @param ids 待删除的 id
     * @return 是否成功
     * @author jing
     * @date 2023/3/31 16:37
     */
    R<Void> batchDelete(List<Long> ids);

    /**
     * 下载小说
     *
     * @param novelId  小说Id
     * @param response 响应
     * @author jing
     * @date 2021/11/12 16:40
     */
    void download(Long novelId, HttpServletResponse response);

    /**
     * 保存小说
     *
     * @param novelId 小说Id
     * @param chapters 章节列表
     */
    void saveNovel(Long novelId, List<ChapterItem> chapters);

    /**
     * 采集单章内容
     *
     * @param chapterId 章节Id
     */
    void singleContentCrawl(Long chapterId);

}
