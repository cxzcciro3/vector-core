package com.cicero.vector.core.repository;

import com.cicero.vector.core.domain.SearchQuery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SearchQueryRepository extends JpaRepository<SearchQuery, Long> {
    List<SearchQuery> findAllByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<SearchQuery> findByIdAndUserId(Long id, Long userId);
}
