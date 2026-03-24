package com.cicero.vector.core.dto.document;

import com.cicero.vector.core.domain.Document;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DocumentResponse {
    private Long id;
    private String title;
    private String fileName;
    private String contentType;
    private Long size;
    private String indexingStatus;
    private LocalDateTime createdAt;

    public static DocumentResponse fromEntity(Document doc) {
        return DocumentResponse.builder()
                .id(doc.getId())
                .title(doc.getTitle())
                .fileName(doc.getFileName())
                .contentType(doc.getContentType())
                .size(doc.getSize())
                .indexingStatus(doc.getIndexingStatus().name())
                .createdAt(doc.getCreatedAt())
                .build();
    }
}
