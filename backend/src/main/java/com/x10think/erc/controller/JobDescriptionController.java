package com.x10think.erc.controller;

import com.x10think.erc.dto.response.JobDescriptionDTO;
import com.x10think.erc.repository.JobDescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Reference data for the Quotation form's job description dropdown (spec section 7). */
@RestController
@RequestMapping("/api/job-descriptions")
@RequiredArgsConstructor
public class JobDescriptionController {

    private final JobDescriptionRepository jobDescriptionRepository;

    @GetMapping
    public List<JobDescriptionDTO> list() {
        return jobDescriptionRepository.findByActiveTrue().stream()
                .map(jd -> new JobDescriptionDTO(jd.getId(), jd.getCode(), jd.getLabel()))
                .toList();
    }
}
