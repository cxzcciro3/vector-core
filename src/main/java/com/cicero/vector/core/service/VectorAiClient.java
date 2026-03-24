package com.cicero.vector.core.service;

import com.cicero.vector.core.dto.vector.VectorIndexRequest;
import com.cicero.vector.core.dto.vector.VectorSearchRequest;
import com.cicero.vector.core.dto.vector.VectorSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class VectorAiClient {

    private final WebClient vectorAiWebClient;

    public Mono<Void> indexDocument(String documentId, String text) {
        VectorIndexRequest request = new VectorIndexRequest(documentId, text);
        
        return vectorAiWebClient.post()
                .uri("/vector/index")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<VectorSearchResponse> search(String query, int topK) {
        VectorSearchRequest request = new VectorSearchRequest(query, topK);
        
        return vectorAiWebClient.post()
                .uri("/vector/search")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(VectorSearchResponse.class);
    }
}
