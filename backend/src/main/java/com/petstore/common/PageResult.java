package com.petstore.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.util.List;

/**
 * 分页响应结果（与前端 Vue 的 PageResult 格式对齐）
 *
 * @param <T> 数据类型
 */
@Data
public class PageResult<T> {

    /** 当前页数据列表 */
    private List<T> content;

    /** 总记录数 */
    private long totalElements;

    /** 总页数 */
    private int totalPages;

    /** 当前页码（0-based） */
    private int number;

    /** 每页大小 */
    private int size;

    /** 是否第一页 */
    private boolean first;

    /** 是否最后一页 */
    private boolean last;

    public PageResult(List<T> content, long total, int page, int size) {
        this.content = content;
        this.totalElements = total;
        this.size = size;
        this.number = page;
        this.totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        this.first = page == 0;
        this.last = page >= this.totalPages - 1;
    }

    /**
     * 从 MyBatis Plus 分页对象构造
     */
    public static <T> PageResult<T> of(Page<T> page) {
        return new PageResult<>(
                page.getRecords(),
                page.getTotal(),
                (int) (page.getCurrent() - 1),
                (int) page.getSize()
        );
    }

    /**
     * 从列表构造（不分页）
     */
    public static <T> PageResult<T> ofList(List<T> list) {
        return new PageResult<>(list, list.size(), 0, list.size());
    }
}
