package com.aurixpay.core.controller;

import com.aurixpay.core.dto.BeneficiaryDTO;
import com.aurixpay.core.service.BeneficiaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/beneficiaries")
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    @PostMapping
    public ResponseEntity<BeneficiaryDTO> create(Principal principal, @Valid @RequestBody BeneficiaryDTO request) {
        return ResponseEntity.ok(beneficiaryService.create(principal.getName(), request));
    }

    @GetMapping
    public ResponseEntity<List<BeneficiaryDTO>> getAll(Principal principal) {
        return ResponseEntity.ok(beneficiaryService.getAll(principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(Principal principal, @PathVariable UUID id) {
        beneficiaryService.delete(principal.getName(), id);
        return ResponseEntity.ok().build();
    }
}