package com.aub.smd.auth.model;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Writes and reads {@link BoSessionEntity} rows. */
public interface BoSessionRepository extends JpaRepository<BoSessionEntity, UUID> {

    /** @return 1 if the session is still open (and now touched), 0 if it has ended or does not exist */
    @Modifying
    @Query("update BoSessionEntity s set s.lastSeenAt = :now where s.id = :id and s.endedAt is null")
    int touch(@Param("id") UUID id, @Param("now") Instant now);
}
