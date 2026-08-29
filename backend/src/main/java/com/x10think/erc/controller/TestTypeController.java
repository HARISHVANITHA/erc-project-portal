package com.x10think.erc.controller;

import com.x10think.erc.dto.response.TestTypeDTO;
import com.x10think.erc.repository.TestTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Reference data for the testing form's test-type dropdown (spec section 22). */
@RestController
@RequestMapping("/api/test-types")
@RequiredArgsConstructor
public class TestTypeController {

    private final TestTypeRepository testTypeRepository;

    @GetMapping
    public List<TestTypeDTO> list() {
        return testTypeRepository.findByActiveTrue().stream()
                .map(t -> new TestTypeDTO(t.getId(), t.getCode(), t.getLabel()))
                .toList();
    }
}
