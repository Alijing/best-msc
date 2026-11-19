package com.jing.msc.cobweb.service.book.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.jing.msc.cobweb.entity.book.NovelChapter;
import com.jing.msc.cobweb.mapper.book.NovelChapterMapper;
import com.jing.msc.cobweb.service.book.NovelChapterService;
import org.springframework.stereotype.Service;

/**
 * @author : jing
 * @projectName : magic
 * @packageName : com.jing.magic.service.impl
 * @date : 2021/11/12 10:26
 * @description :
 */
@Service("novelChapterService")
public class NovelChapterServiceImpl extends ServiceImpl<NovelChapterMapper, NovelChapter> implements NovelChapterService {

}
