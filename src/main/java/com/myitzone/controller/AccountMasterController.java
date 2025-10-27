package com.myitzone.controller;
import com.myitzone.Service.ServiceImpl.AccountMasterServiceImpl;
import com.myitzone.dto.AccountMasterDto;
import com.myitzone.entity.AccountMaster;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountMasterController {

    private final AccountMasterServiceImpl accountMasterService;

    // ---------------- CREATE ACCOUNT ----------------
    @PostMapping
    public ResponseEntity<AccountMasterDto> createAccount(@RequestBody AccountMaster account) {
        AccountMaster saved = accountMasterService.createAccount(account);
        return ResponseEntity.ok(accountMasterService.convertToDTO(saved));
    }

    // ---------------- UPDATE ACCOUNT ----------------
    @PutMapping("/{id}")
    public ResponseEntity<AccountMasterDto> updateAccount(
            @PathVariable Long id,
            @RequestBody AccountMaster account) {
        AccountMaster updated = accountMasterService.updateAccount(id, account);
        return ResponseEntity.ok(accountMasterService.convertToDTO(updated));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountMasterDto> getAccountById(@PathVariable Long id) {
        AccountMaster account = accountMasterService.getAccountById(id);
        return ResponseEntity.ok(accountMasterService.convertToDTO(account));
    }

    @GetMapping
    public ResponseEntity<List<AccountMasterDto>> getAllAccounts() {
        List<AccountMaster> accounts = accountMasterService.getAllAccounts();
        List<AccountMasterDto> dtos = accounts.stream()
                .map(accountMasterService::convertToDTO)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAccount(@PathVariable Long id) {
        accountMasterService.deleteAccount(id);
        return ResponseEntity.ok("Account deleted successfully");
    }
}
