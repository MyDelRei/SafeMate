package com.aub.smd.auth.model;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Reads and writes {@link BoUserEntity} rows. */
public interface BoUserRepository extends JpaRepository<BoUserEntity, Long> {

    /** Usernames are unique ignoring case (ux_bo_user_username on lower(username)). */
    Optional<BoUserEntity> findByUsernameIgnoreCase(String username);
}
