package com.aub.smd.auth.model;

/**
 * Back office roles ({@code bo_user.role}). Spring Security sees them as {@code ROLE_<name>}.
 * <p>
 * Rules: one role only (ADMIN); more roles are out of scope (CLAUDE.md §2).
 */
public enum BoRole {
    ADMIN
}
