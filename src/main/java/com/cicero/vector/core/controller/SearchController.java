package com.cicero.vector.core.controller;

import com.cicero.vector.core.dto.search.SearchRequestDto;
import com.cicero.vector.core.dto.vector.VectorSearchResponse;
import com.cicero.vector.core.security.CustomUserDetails;
import com.cicero.vector.core.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @PostMapping
    public ResponseEntity<VectorSearchResponse> search(
            @RequestBody SearchRequestDto request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        return ResponseEntity.ok(searchService.search(request, userDetails.getUser()));
    }
}
