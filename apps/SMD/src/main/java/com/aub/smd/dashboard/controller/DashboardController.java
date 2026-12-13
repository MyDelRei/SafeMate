package com.aub.smd.dashboard.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Dashboard menu: {@code /} redirects here.
 * <p>
 * Empty page ("Coming soon") on purpose: its content is not designed yet (CLAUDE.md §2).
 */
@Controller
class DashboardController {

    @GetMapping("/")
    String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    String index() {
        return "dashboard/index";
    }
}
