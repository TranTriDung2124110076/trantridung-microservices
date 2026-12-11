package com.example.assignmentservice.controller;

import com.example.assignmentservice.dto.AssignmentResponse;
import com.example.assignmentservice.service.AssignmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {
    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public List<AssignmentResponse> getAll() {
        return assignmentService.getAll();
    }

    @GetMapping("/delivery/{deliveryId}")
    public AssignmentResponse getByDelivery(@PathVariable Long deliveryId) {
        return assignmentService.getByDeliveryId(deliveryId);
    }
}