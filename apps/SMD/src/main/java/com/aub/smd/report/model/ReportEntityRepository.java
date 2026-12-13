package com.aub.smd.report.model;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Reads the report catalog ({@link ReportEntity} with its columns and filters). */
public interface ReportEntityRepository extends JpaRepository<ReportEntity, Long> {

    List<ReportEntity> findByEnabledTrueOrderBySortOrderAscNameAsc();

    Optional<ReportEntity> findByCodeAndEnabledTrue(String code);
}
