package com.unsecuredapikeys.repository;

import com.unsecuredapikeys.model.Finding;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FindingRepository extends JpaRepository<Finding, Long> {

    Page<Finding> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Finding> findByScanIdOrderByCreatedAtDesc(Long scanId, Pageable pageable);

    Page<Finding> findBySecretTypeOrderByCreatedAtDesc(String secretType, Pageable pageable);

    @Query("SELECT f FROM Finding f WHERE f.repoUrl LIKE %:repoUrl% ORDER BY f.createdAt DESC")
    Page<Finding> findByRepoUrlContaining(@Param("repoUrl") String repoUrl, Pageable pageable);

    @Query("SELECT f.secretType, COUNT(f) FROM Finding f GROUP BY f.secretType ORDER BY COUNT(f) DESC")
    List<Object[]> countBySecretType();

    @Query("SELECT CAST(f.createdAt AS date), COUNT(f) FROM Finding f GROUP BY CAST(f.createdAt AS date) ORDER BY CAST(f.createdAt AS date) DESC")
    List<Object[]> countByDay();

    long countByScanId(Long scanId);
}
