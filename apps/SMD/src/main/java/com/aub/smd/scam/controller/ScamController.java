package com.aub.smd.scam.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * ML → Scam Model menu.
 * <p>
 * Empty page ("Coming soon") on purpose: scam model logic is out of scope for now (CLAUDE.md §2).
 */
@Controller
class ScamController {

    @GetMapping("/ml/scam")
    String index() {
        return "scam/index";
    }
}
