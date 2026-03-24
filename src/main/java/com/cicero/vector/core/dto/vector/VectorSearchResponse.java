package com.cicero.vector.core.dto.vector;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VectorSearchResponse {
    private List<SearchResult> results;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SearchResult {
        private String documentId;
        private Double score;
        private String textChunk;
    }
}
