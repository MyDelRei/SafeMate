package com.aub.smd.auth.model;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Writes and reads {@link BoAuthEventEntity} rows. */
public interface BoAuthEventRepository extends JpaRepository<BoAuthEventEntity, Long> {

    List<BoAuthEventEntity> findByUsernameOrderByIdAsc(String username);
}
