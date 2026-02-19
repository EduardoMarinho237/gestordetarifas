package com.projetoras.gestordetarifas.application.common.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaginacaoDTO {

    private Integer offset;
    private Integer limit;
    private Integer returnedQuantity;
    private Long totalRecords;

    public Integer getCurrentPage() {
        if (limit == null || limit <= 0) return 1;
        return (offset / limit) + 1;
    }

    public Integer getTotalPages() {
        if (limit == null || limit <= 0) return 1;
        return (int) Math.ceil((double) totalRecords / limit);
    }

    public Boolean getHasNext() {
        return getCurrentPage() < getTotalPages();
    }

    public Boolean getHasPrevious() {
        return getCurrentPage() > 1;
    }

    public void validateOffsetMax(Long totalRecords) {
        if (offset != null && totalRecords != null && offset >= totalRecords) {
            throw new IllegalArgumentException("Offset exceeds the total number of available records");
        }
    }
}
