package com.unsecuredapikeys.repository;

import com.unsecuredapikeys.model.Scan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScanRepository extends JpaRepository<Scan, Long> {

    Page<Scan> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<Scan> findByStatus(Scan.ScanStatus status);

    long countByStatus(Scan.ScanStatus status);

    @Query("SELECT COALESCE(SUM(s.reposScanned), 0) FROM Scan s WHERE s.status = 'COMPLETED'")
    long sumReposScanned();
}
