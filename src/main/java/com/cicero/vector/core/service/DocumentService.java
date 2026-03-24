package com.cicero.vector.core.service;

import com.cicero.vector.core.domain.Document;
import com.cicero.vector.core.domain.IndexingStatus;
import com.cicero.vector.core.domain.User;
import com.cicero.vector.core.dto.document.DocumentResponse;
import com.cicero.vector.core.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final VectorAiClient vectorAiClient;

    public DocumentResponse uploadDocument(MultipartFile file, User user) {
        
        // Simulating physical file save and text extraction:
        // In a real scenario, this delegates or saves to S3.
        String dummyExtractedText = extractText(file);

        Document doc = Document.builder()
                .owner(user)
                .title(file.getOriginalFilename() != null ? file.getOriginalFilename() : "Untitled")
                .fileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .indexingStatus(IndexingStatus.PROCESSING)
                .build();

        final Document savedDoc = documentRepository.save(doc);

        // Async dispatch
        vectorAiClient.indexDocument(String.valueOf(savedDoc.getId()), dummyExtractedText)
                .doOnSuccess(ignored -> {
                    savedDoc.setIndexingStatus(IndexingStatus.COMPLETED);
                    documentRepository.save(savedDoc);
                })
                .doOnError(error -> {
                    log.error("Failed to index document {}", savedDoc.getId(), error);
                    savedDoc.setIndexingStatus(IndexingStatus.FAILED);
                    documentRepository.save(savedDoc);
                })
                .subscribe(); // non-blocking call since return type is Mono<Void>

        return DocumentResponse.fromEntity(savedDoc);
    }

    private String extractText(MultipartFile file) {
        // Since no complex extraction allowed here per spec,
        // we just return a placeholder or parse if it's plain text.
        try {
            if ("text/plain".equals(file.getContentType())) {
                return new String(file.getBytes());
            }
        } catch (Exception e) {
            log.warn("Failed to extract raw text");
        }
        return "Simulated extracted content for " + file.getOriginalFilename();
    }

    public List<DocumentResponse> listDocuments(User user) {
        return documentRepository.findAllByOwnerId(user.getId())
                .stream()
                .map(DocumentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public DocumentResponse getDocument(Long id, User user) {
        Document doc = documentRepository.findByIdAndOwnerId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));
        return DocumentResponse.fromEntity(doc);
    }

    public void deleteDocument(Long id, User user) {
        Document doc = documentRepository.findByIdAndOwnerId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));
        documentRepository.delete(doc);
    }
}
