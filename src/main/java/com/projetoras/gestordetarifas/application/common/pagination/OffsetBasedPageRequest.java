package com.projetoras.gestordetarifas.application.common.pagination;

import java.io.Serial;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.AbstractPageRequest;

public class OffsetBasedPageRequest extends AbstractPageRequest {

    @Serial
    private static final long serialVersionUID = 1L;

    private final long offset;
    private final Sort sort;

    public OffsetBasedPageRequest(long offset, int pageSize) {
        this(offset, pageSize, Sort.unsorted());
    }

    public OffsetBasedPageRequest(long offset, int pageSize, Sort sort) {
        super(calculatePageNumber(offset, pageSize), pageSize);
        if (offset < 0) {
            throw new IllegalArgumentException("Offset must not be negative");
        }
        this.offset = offset;
        this.sort = sort == null ? Sort.unsorted() : sort;
    }

    private static int calculatePageNumber(long offset, int pageSize) {
        if (pageSize <= 0) {
            throw new IllegalArgumentException("Page size must be greater than 0");
        }
        return (int) (offset / pageSize);
    }

    @Override
    public long getOffset() {
        return offset;
    }

    @Override
    public Sort getSort() {
        return sort;
    }

    @Override
    public Pageable next() {
        return new OffsetBasedPageRequest(getOffset() + getPageSize(), getPageSize(), getSort());
    }

    @Override
    public Pageable previous() {
        return hasPrevious() ? new OffsetBasedPageRequest(getOffset() - getPageSize(), getPageSize(), getSort()) : this;
    }

    @Override
    public Pageable first() {
        return new OffsetBasedPageRequest(0, getPageSize(), getSort());
    }

    @Override
    public Pageable withPage(int pageNumber) {
        if (pageNumber < 0) {
            throw new IllegalArgumentException("Page number must not be negative");
        }
        return new OffsetBasedPageRequest((long) pageNumber * getPageSize(), getPageSize(), getSort());
    }
}
