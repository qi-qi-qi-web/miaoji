package edu.nxu.miaoji.common;

import java.util.List;

/**
 * 统一分页结构；空结果也返回具体页码、页容量和总页数。
 */
public record PageResult<T>(List<T> list, long total, int page, int size, long pages) {

    public static <T> PageResult<T> of(List<T> list, long total, int page, int size) {
        long pages = total == 0 ? 0 : (total + size - 1) / size;
        return new PageResult<>(list, total, page, size, pages);
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return of(List.of(), 0, page, size);
    }
}
