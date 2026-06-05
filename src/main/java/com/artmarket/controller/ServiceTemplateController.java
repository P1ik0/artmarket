package com.artmarket.controller;

import com.artmarket.dto.response.ServiceTemplateResponse;
import com.artmarket.service.ServiceTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-templates")
@RequiredArgsConstructor
@Tag(name = "Service Templates", description = "Predefined service description templates")
public class ServiceTemplateController {

    private final ServiceTemplateService serviceTemplateService;

    @GetMapping
    @Operation(summary = "Get all templates grouped by category")
    public ResponseEntity<Map<String, List<ServiceTemplateResponse>>> getAll() {
        return ResponseEntity.ok(serviceTemplateService.findGroupedByCategory());
    }

    @GetMapping("/{category}")
    @Operation(summary = "Get templates for a specific category")
    public ResponseEntity<List<ServiceTemplateResponse>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(serviceTemplateService.findByCategory(category));
    }
}
