
package com.karina.prriskanalyzer.controller;

import com.karina.prriskanalyzer.entity.RiskyFile;
import com.karina.prriskanalyzer.service.RiskyFileService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risky-files")
public class RiskyFileController {

    private final RiskyFileService riskyFileService;

    public RiskyFileController(RiskyFileService riskyFileService) {
        this.riskyFileService = riskyFileService;
    }

    @GetMapping
    public List<RiskyFile> getAllRiskyFiles() {
        return riskyFileService.getAllRiskyFiles();
    }

    @GetMapping("/repository")
    public List<RiskyFile> getRiskyFilesByRepository(
            @RequestParam String name) {

        return riskyFileService.getRiskyFilesByRepository(name);
    }
}
