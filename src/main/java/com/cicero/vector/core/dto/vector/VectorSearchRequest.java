package com.cicero.vector.core.dto.vector;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VectorSearchRequest {
    private String query;
    private Integer topK;
}
