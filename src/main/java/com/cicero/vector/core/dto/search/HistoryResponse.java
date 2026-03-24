package com.cicero.vector.core.dto.search;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HistoryResponse {
    private Long id;
    private String queryText;
    private Map<String, Object> parameters;
    private Integer resultCount;
    private LocalDateTime createdAt;
}
