package com.aurixpay.core.controller;

import com.aurixpay.core.dto.AccountDTO;
import com.aurixpay.core.dto.DepositDTO;
import com.aurixpay.core.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/me")
    public ResponseEntity<AccountDTO> getMyAccount(Principal principal) {
        return ResponseEntity.ok(accountService.getMyAccount(principal.getName()));
    }

    @PostMapping("/me/deposit")
    public ResponseEntity<DepositDTO> deposit(Principal principal, @Valid @RequestBody DepositDTO request) {
        return ResponseEntity.ok(accountService.deposit(principal.getName(), request));
    }
}