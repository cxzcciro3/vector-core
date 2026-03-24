package com.cicero.vector.core.controller;

import com.cicero.vector.core.domain.SearchQuery;
import com.cicero.vector.core.dto.search.HistoryResponse;
import com.cicero.vector.core.repository.SearchQueryRepository;
import com.cicero.vector.core.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/history")
@RequiredArgsConstructor
public class HistoryController {

    private final SearchQueryRepository searchQueryRepository;

    @GetMapping
    public ResponseEntity<List<HistoryResponse>> getHistory(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        List<HistoryResponse> history = searchQueryRepository
                .findAllByUserIdOrderByCreatedAtDesc(userDetails.getUser().getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(history);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistoryResponse> getHistoryById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        SearchQuery query = searchQueryRepository.findByIdAndUserId(id, userDetails.getUser().getId())
                .orElseThrow(() -> new IllegalArgumentException("History record not found"));

        return ResponseEntity.ok(mapToResponse(query));
    }

    private HistoryResponse mapToResponse(SearchQuery query) {
        return HistoryResponse.builder()
                .id(query.getId())
                .queryText(query.getQueryText())
                .parameters(query.getParameters())
                .resultCount(query.getResultCount())
                .createdAt(query.getCreatedAt())
                .build();
    }
}
