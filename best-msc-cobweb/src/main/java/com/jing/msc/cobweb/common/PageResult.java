package com.jing.msc.cobweb.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jing.common.core.base.R;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页结果
 * <p>
 * 作为 {@link R#getData()} 的 data 使用，统一分页接口的响应结构。
 * <pre>
 * {
 *   "code": 200,
 *   "msg": "ok",
 *   "data": {
 *     "list":     [ ... ],
 *     "total":    100,
 *     "pageNum":  1,
 *     "pageSize": 10,
 *     "pages":    10
 *   }
 * }
 * </pre>
 * <p>
 * 转换示例（MyBatis-Plus IPage → PageResult）：
 * <pre>
 * IPage&lt;SysUser&gt; mpPage = userMapper.selectPage(mpPageReq, wrapper);
 * return R.ok(PageResult.of(
 *         mpPage.getRecords(),
 *         mpPage.getTotal(),
 *         mpPage.getCurrent(),
 *         mpPage.getSize()));
 * </pre>
 *
 * @param <T> 列表元素类型
 * @author jing
 */
@Data
@Schema(title = "分页结果", description = "分页接口的 data 字段结构：当前页数据 + 总记录数 + 分页元信息")
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "当前页数据列表")
    private List<T> list;

    @Schema(description = "总记录数", example = "100")
    private Long total;

    @Schema(description = "当前页码（从 1 开始）", example = "1")
    private Long pageNum;

    @Schema(description = "每页大小", example = "10")
    private Long pageSize;

    @Schema(description = "总页数", example = "10")
    private Long pages;

    public PageResult() {
    }

    /**
     * 构造分页结果（自动计算总页数）
     *
     * @param list     当前页数据
     * @param total    总记录数
     * @param pageNum  当前页码（从 1 开始）
     * @param pageSize 每页大小
     */
    public static <T> PageResult<T> of(List<T> list, long total, long pageNum, long pageSize) {
        PageResult<T> p = new PageResult<>();
        p.setList(list);
        p.setTotal(total);
        p.setPageNum(pageNum);
        p.setPageSize(pageSize);
        p.setPages(computePages(total, pageSize));
        return p;
    }

    /**
     * 从 MyBatis-Plus 的 {@link IPage} 构造分页结果（自动读取 records/total/current/size）
     *
     * @param page MyBatis-Plus 分页对象
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        return of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 空分页（默认第 1 页、每页 10 条）
     */
    public static <T> PageResult<T> empty() {
        return of(Collections.emptyList(), 0L, 1L, 10L);
    }

    /**
     * 计算总页数（向上取整）
     */
    private static long computePages(long total, long pageSize) {
        if (pageSize <= 0 || total <= 0) {
            return 0L;
        }
        return (total + pageSize - 1) / pageSize;
    }
}
