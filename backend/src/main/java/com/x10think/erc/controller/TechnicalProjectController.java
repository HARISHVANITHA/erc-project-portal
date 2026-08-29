package com.x10think.erc.controller;

import com.x10think.erc.dto.response.ProjectSummaryDTO_Technical;
import com.x10think.erc.service.TechnicalProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Deliberately its own path (not /api/projects/technical) so it can never
 *  collide with ProjectController's /api/projects/{id} pattern. */
@RestController
@RequestMapping("/api/technical/projects")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TECHNICAL')")
public class TechnicalProjectController {

    private final TechnicalProjectService technicalProjectService;

    @GetMapping
    public List<ProjectSummaryDTO_Technical> list() {
        return technicalProjectService.listVisible();
    }
}
