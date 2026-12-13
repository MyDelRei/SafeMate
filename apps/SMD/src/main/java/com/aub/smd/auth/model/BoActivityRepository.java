package com.aub.smd.auth.model;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/** Writes and reads {@link BoActivityEntity} rows. */
public interface BoActivityRepository extends JpaRepository<BoActivityEntity, Long> {

    List<BoActivityEntity> findBySessionIdOrderByIdAsc(UUID sessionId);
}
