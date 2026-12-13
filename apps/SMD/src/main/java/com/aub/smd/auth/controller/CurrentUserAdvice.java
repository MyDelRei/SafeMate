package com.aub.smd.auth.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.aub.smd.auth.dto.CurrentUser;

/**
 * Adds {@code currentUser} to every page model (null when not signed in), for the sidebar.
 * <p>
 * Has no dependencies on purpose, so it also loads in MVC test slices.
 */
@ControllerAdvice
class CurrentUserAdvice {

    @ModelAttribute("currentUser")
    CurrentUser currentUser(Principal principal) {
        return principal == null ? null : new CurrentUser(principal.getName());
    }
}
