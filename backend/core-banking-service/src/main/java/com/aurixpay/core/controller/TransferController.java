package com.aurixpay.core.controller;

import com.aurixpay.core.dto.TransferRequest;
import com.aurixpay.core.dto.TransactionDTO;
import com.aurixpay.core.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/transfers")
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    public ResponseEntity<TransactionDTO> transfer(Principal principal, @Valid @RequestBody TransferRequest request) {

        return ResponseEntity.ok(transferService.transfer(principal.getName(), request));
    }
}