package com.cicero.vector.core.repository;

import com.cicero.vector.core.domain.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findAllByOwnerId(Long ownerId);
    Optional<Document> findByIdAndOwnerId(Long id, Long ownerId);
}
