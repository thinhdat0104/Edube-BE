package com.edube.backend.controller;

import com.edube.backend.dto.CreditTransactionDto;
import com.edube.backend.service.CreditTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing CreditTransaction operations
 */
@RestController
@RequestMapping("/api/credit-transactions")
@RequiredArgsConstructor
public class CreditTransactionController {
    
    private final CreditTransactionService creditTransactionService;
    
    /**
     * Create a new credit transaction
     * POST /api/credit-transactions
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<CreditTransactionDto> createCreditTransaction(
            @Valid @RequestBody CreditTransactionDto creditTransactionDto) {
        CreditTransactionDto createdTransaction = creditTransactionService.createCreditTransaction(creditTransactionDto);
        return new ResponseEntity<>(createdTransaction, HttpStatus.CREATED);
    }
    
    /**
     * Get a credit transaction by ID
     * GET /api/credit-transactions/{id}
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<CreditTransactionDto> getCreditTransaction(@PathVariable Integer id) {
        CreditTransactionDto transaction = creditTransactionService.getCreditTransaction(id);
        return ResponseEntity.ok(transaction);
    }
    
    /**
     * Get all credit transactions with pagination
     * GET /api/credit-transactions
     */
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Page<CreditTransactionDto>> getAllCreditTransactions(Pageable pageable) {
        Page<CreditTransactionDto> transactions = creditTransactionService.getAllCreditTransactions(pageable);
        return ResponseEntity.ok(transactions);
    }
    
    /**
     * Update a credit transaction
     * PUT /api/credit-transactions/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<CreditTransactionDto> updateCreditTransaction(
            @PathVariable Integer id,
            @Valid @RequestBody CreditTransactionDto creditTransactionDto) {
        CreditTransactionDto updatedTransaction = 
                creditTransactionService.updateCreditTransaction(id, creditTransactionDto);
        return ResponseEntity.ok(updatedTransaction);
    }
    
    /**
     * Delete a credit transaction
     * DELETE /api/credit-transactions/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteCreditTransaction(@PathVariable Integer id) {
        creditTransactionService.deleteCreditTransaction(id);
        return ResponseEntity.noContent().build();
    }
}