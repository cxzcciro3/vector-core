package com.cicero.vector.core.service;

import com.cicero.vector.core.domain.SearchQuery;
import com.cicero.vector.core.domain.User;
import com.cicero.vector.core.dto.search.SearchRequestDto;
import com.cicero.vector.core.dto.vector.VectorSearchResponse;
import com.cicero.vector.core.repository.SearchQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final VectorAiClient vectorAiClient;
    private final SearchQueryRepository searchQueryRepository;

    public VectorSearchResponse search(SearchRequestDto request, User user) {
        
        // 1. Send query to vector-ai
        VectorSearchResponse response = vectorAiClient.search(request.getQuery(), request.getTopK()).block();

        // 2. Prepare parameters to save in history
        Map<String, Object> params = new HashMap<>();
        if (request.getFilters() != null) {
            params.put("filters", request.getFilters());
        }
        params.put("topK", request.getTopK());

        int resultCount = response != null && response.getResults() != null ? response.getResults().size() : 0;

        // 3. Save to SearchQuery history
        SearchQuery queryRecord = SearchQuery.builder()
                .user(user)
                .queryText(request.getQuery())
                .parameters(params)
                .resultCount(resultCount)
                .build();
        
        searchQueryRepository.save(queryRecord);

        return response;
    }
}
