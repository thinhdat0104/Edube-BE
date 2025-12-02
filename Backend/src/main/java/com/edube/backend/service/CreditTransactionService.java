package com.edube.backend.service;

import com.edube.backend.dto.CreditTransactionDto;
import com.edube.backend.enums.TransactionTypes;
import com.edube.backend.exception.ResourceNotFoundException;
import com.edube.backend.mapper.CreditTransactionMapper;
import com.edube.backend.model.CreditTransaction;
import com.edube.backend.model.Learner;
import com.edube.backend.model.Payment;
import com.edube.backend.repository.CreditTransactionRepository;
import com.edube.backend.repository.LearnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CreditTransactionService {

    private final CreditTransactionRepository creditTransactionRepository;
    private final LearnerRepository learnerRepository;
    private final CreditTransactionMapper creditTransactionMapper; // Sẽ tạo mapper này ở bước sau

    // --- THÊM PHƯƠNG THỨC MỚI ---
    @Transactional
    public void processCreditDeposit(Learner learner, Payment payment) {
        // 1. Tạo bản ghi giao dịch credit
        CreditTransaction transaction = new CreditTransaction();
        transaction.setLearner(learner);
        transaction.setPayment(payment);
        transaction.setAmount(payment.getAmount());
        transaction.setType(TransactionTypes.purchase);
        transaction.setDescription("Nạp credit qua " + payment.getPaymentMethod() + " với mã: " + payment.getExternalReference());
        transaction.setCreatedAt(LocalDateTime.now());
        creditTransactionRepository.save(transaction);

        // 2. Cập nhật số dư của learner
        BigDecimal currentBalance = learner.getCreditBalance() == null ? BigDecimal.ZERO : learner.getCreditBalance();
        BigDecimal newBalance = currentBalance.add(payment.getAmount());
        learner.setCreditBalance(newBalance);
        learnerRepository.save(learner);
    }
    // --- KẾT THÚC ---

    public CreditTransactionDto createCreditTransaction(CreditTransactionDto creditTransactionDto) {
        CreditTransaction creditTransaction = creditTransactionMapper.toEntity(creditTransactionDto);
        CreditTransaction savedTransaction = creditTransactionRepository.save(creditTransaction);
        return creditTransactionMapper.toDto(savedTransaction);
    }

    @Transactional(readOnly = true)
    public CreditTransactionDto getCreditTransaction(Integer id) {
        CreditTransaction transaction = creditTransactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credit transaction not found with id: " + id));
        return creditTransactionMapper.toDto(transaction);
    }

    @Transactional(readOnly = true)
    public Page<CreditTransactionDto> getAllCreditTransactions(Pageable pageable) {
        return creditTransactionRepository.findAll(pageable).map(creditTransactionMapper::toDto);
    }

    public CreditTransactionDto updateCreditTransaction(Integer id, CreditTransactionDto creditTransactionDto) {
        CreditTransaction existingTransaction = creditTransactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credit transaction not found with id: " + id));

        existingTransaction.setDescription(creditTransactionDto.getDescription());
        existingTransaction.setReferenceId(creditTransactionDto.getReferenceId());
        existingTransaction.setReferenceType(creditTransactionDto.getReferenceType());

        CreditTransaction updatedTransaction = creditTransactionRepository.save(existingTransaction);
        return creditTransactionMapper.toDto(updatedTransaction);
    }

    public void deleteCreditTransaction(Integer id) {
        if (!creditTransactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Credit transaction not found with id: " + id);
        }
        creditTransactionRepository.deleteById(id);
    }
}