package com.unsecuredapikeys.repository;

import com.unsecuredapikeys.model.ScannedRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScannedRepoRepository extends JpaRepository<ScannedRepo, Long> {
    Optional<ScannedRepo> findByRepoName(String repoName);
    
    boolean existsByRepoNameAndHasFindingsIsFalse(String repoName);
    
    @Query("SELECT s FROM ScannedRepo s WHERE " +
           "(:name IS NULL OR LOWER(s.repoName) LIKE :name) AND " +
           "(:hasFindings IS NULL OR s.hasFindings = :hasFindings) AND " +
           "(:scanId IS NULL OR s.scanId = :scanId) " +
           "ORDER BY s.scannedAt DESC")
    Page<ScannedRepo> findWithFilters(
            @Param("name") String name,
            @Param("hasFindings") Boolean hasFindings,
            @Param("scanId") Long scanId,
            Pageable pageable
    );

    Page<ScannedRepo> findAllByOrderByScannedAtDesc(Pageable pageable);
}
