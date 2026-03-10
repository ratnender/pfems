package com.afuturix.pfems.service;

import com.afuturix.pfems.dto.IncomeRecordDTO;
import com.afuturix.pfems.entity.IncomeRecord;
import com.afuturix.pfems.entity.Transaction;
import com.afuturix.pfems.repository.AccountRepository;
import com.afuturix.pfems.repository.IncomeRecordRepository;
import com.afuturix.pfems.repository.TransactionRepository;
import com.afuturix.pfems.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncomeRecordService {

    private final IncomeRecordRepository incomeRecordRepository;
    private final UserProfileRepository userProfileRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final RetroactiveChangeService retroactiveChangeService;

    @Transactional
    public IncomeRecord createIncomeRecord(IncomeRecordDTO dto) {
        log.info("Creating income record for profile {}", dto.getProfileId());

        var profile = userProfileRepository.findById(dto.getProfileId())
                .orElseThrow(() -> new RuntimeException("Profile not found: " + dto.getProfileId()));

        IncomeRecord incomeRecord = IncomeRecord.builder()
                .profile(profile)
                .account(dto.getAccountId() != null ?
                        accountRepository.findById(dto.getAccountId()).orElse(null) : null)
                .incomeType(dto.getIncomeType())
                .grossAmount(dto.getGrossAmount())
                .netAmount(dto.getNetAmount())
                .pfEmployee(dto.getPfEmployee())
                .pfEmployer(dto.getPfEmployer())
                .taxDeducted(dto.getTaxDeducted())
                .otherDeductions(dto.getOtherDeductions())
                .transactionDate(dto.getTransactionDate())
                .entryDate(LocalDate.now())
                .description(dto.getDescription())
                .build();

        incomeRecord = incomeRecordRepository.save(incomeRecord);

        // Create transaction ledger entry
        createTransactionLedger(incomeRecord);

        // Check if retroactive (transaction_date < entry_date)
        if (dto.getTransactionDate().isBefore(LocalDate.now().minusDays(7))) {
            log.info("Retroactive income record detected - queuing recalculation");
            retroactiveChangeService.queueRecalculation(
                    dto.getProfileId(), "INCOME_RECORD", incomeRecord.getId(),
                    null, dto.getTransactionDate()
            );
        }

        return incomeRecord;
    }

    @Transactional
    public IncomeRecord updateIncomeRecord(Long id, IncomeRecordDTO dto) {
        log.info("Updating income record {}", id);

        var incomeRecord = incomeRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Income record not found: " + id));

        LocalDate originalDate = incomeRecord.getTransactionDate();

        incomeRecord.setIncomeType(dto.getIncomeType());
        incomeRecord.setGrossAmount(dto.getGrossAmount());
        incomeRecord.setNetAmount(dto.getNetAmount());
        incomeRecord.setPfEmployee(dto.getPfEmployee());
        incomeRecord.setPfEmployer(dto.getPfEmployer());
        incomeRecord.setTaxDeducted(dto.getTaxDeducted());
        incomeRecord.setOtherDeductions(dto.getOtherDeductions());
        incomeRecord.setTransactionDate(dto.getTransactionDate());
        incomeRecord.setDescription(dto.getDescription());

        incomeRecord = incomeRecordRepository.save(incomeRecord);

        // If transaction date changed, trigger recalculation
        if (!originalDate.equals(dto.getTransactionDate())) {
            log.info("Transaction date changed - queuing recalculation");
            retroactiveChangeService.queueRecalculation(
                    incomeRecord.getProfile().getId(), "INCOME_RECORD", id,
                    originalDate, dto.getTransactionDate()
            );
        }

        return incomeRecord;
    }

    @Transactional(readOnly = true)
    public List<IncomeRecord> getIncomeRecordsByProfile(Long profileId) {
        return incomeRecordRepository.findActiveByProfileId(profileId);
    }

    @Transactional(readOnly = true)
    public IncomeRecord getIncomeRecordById(Long id) {
        return incomeRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Income record not found: " + id));
    }

    @Transactional
    public void deleteIncomeRecord(Long id) {
        var incomeRecord = incomeRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Income record not found: " + id));

        incomeRecord.softDelete();
        incomeRecordRepository.save(incomeRecord);

        // Trigger recalculation
        retroactiveChangeService.queueRecalculation(
                incomeRecord.getProfile().getId(), "INCOME_RECORD", id,
                incomeRecord.getTransactionDate(), null
        );
    }

    private void createTransactionLedger(IncomeRecord incomeRecord) {
        Transaction transaction = Transaction.builder()
                .profile(incomeRecord.getProfile())
                .account(incomeRecord.getAccount())
                .transactionType(Transaction.TransactionType.INCOME)
                .referenceType(Transaction.ReferenceType.INCOME_RECORD)
                .referenceId(incomeRecord.getId())
                .creditAmount(incomeRecord.getNetAmount())
                .transactionDate(incomeRecord.getTransactionDate())
                .entryDate(LocalDate.now())
                .description("Income: " + incomeRecord.getIncomeType())
                .build();

        transactionRepository.save(transaction);
    }
}

