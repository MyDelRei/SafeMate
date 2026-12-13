package com.aub.smd.auth.service;

import java.time.Clock;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.aub.smd.auth.model.BoUserEntity;
import com.aub.smd.auth.model.BoUserRepository;
import com.aub.smd.auth.model.BoUserStatus;

/**
 * Loads back office users for Spring Security's login.
 * <p>
 * Returns Spring's own {@link User} so the session stores no SMD classes.
 * <p>
 * Rules: reads {@code bo_user} only; app end users are never looked up here.
 */
@Service
class BoUserDetailsService implements UserDetailsService {

    private final BoUserRepository users;
    private final Clock clock;

    BoUserDetailsService(BoUserRepository users, Clock clock) {
        this.users = users;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        BoUserEntity u = users.findByUsernameIgnoreCase(username == null ? "" : username.strip())
                .orElseThrow(() -> new UsernameNotFoundException("not found")); // shown as "bad credentials"
        return User.withUsername(u.getUsername())
                .password(u.getPasswordHash())
                .roles(u.getRole().name())
                .disabled(u.getStatus() != BoUserStatus.ACTIVE)
                .accountLocked(u.isLocked(clock.instant()))
                .build();
    }
}
