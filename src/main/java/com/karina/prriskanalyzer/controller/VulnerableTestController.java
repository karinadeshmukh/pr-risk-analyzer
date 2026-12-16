
package com.karina.prriskanalyzer.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class VulnerableTestController {

    @GetMapping("/search")
    public String search(@RequestParam String input) {

        String query = "SELECT * FROM users WHERE name = '"
                + input + "'";

        return query;
    }
}
