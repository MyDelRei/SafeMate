package com.aub.smd.report.controller;

import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import com.aub.smd.report.dto.ReportDefinition;
import com.aub.smd.report.dto.ReportPage;
import com.aub.smd.report.dto.ReportRequest;
import com.aub.smd.report.service.ReportService;

/**
 * Global Report menu: report picker, filters, sorted and paged table (CLAUDE.md §9, §15).
 * <p>
 * Rules: no business logic here: read the query → call {@link ReportService} → return a view (CLAUDE.md §4 rule 1).
 */
@Controller
@RequestMapping("/reports")
class ReportController {

    static final String VIEW = "report/index";
    private static final Pattern CODE = Pattern.compile("^[a-z0-9][a-z0-9-]{0,49}$");

    private final ReportService service;

    ReportController(ReportService service) {
        this.service = service;
    }

    /** Menu entry and report picker target (?report=code): open the chosen or the first report. */
    @GetMapping
    String index(@RequestParam(name = "report", required = false) String chosen, Authentication auth, Model model) {
        if (chosen != null && CODE.matcher(chosen).matches()) {
            return "redirect:/reports/" + chosen;
        }
        List<ReportDefinition> reports = service.available(authorities(auth));
        if (!reports.isEmpty()) {
            return "redirect:/reports/" + reports.getFirst().code();
        }
        model.addAttribute("page", null);
        return VIEW;
    }

    /** One report; 404 if it does not exist, is disabled or the user may not open it. */
    @GetMapping("/{code}")
    String show(@PathVariable String code, @RequestParam MultiValueMap<String, String> query, Authentication auth,
                Model model) {
        if (!CODE.matcher(code).matches()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        ReportPage page = service.run(code, ReportRequest.from(query), authorities(auth))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("page", page);
        return VIEW;
    }

    private static Collection<String> authorities(Authentication auth) {
        return auth == null ? List.of() : auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
    }
}
