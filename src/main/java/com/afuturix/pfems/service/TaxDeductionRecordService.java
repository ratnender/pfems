package com.afuturix.pfems.service;

import com.afuturix.pfems.dto.TaxDeductionRecordDTO;
import com.afuturix.pfems.entity.TaxDeductionRecord;
import com.afuturix.pfems.repository.TaxDeductionRecordRepository;
import com.afuturix.pfems.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaxDeductionRecordService {

    private final TaxDeductionRecordRepository taxRepo;
    private final UserProfileRepository profileRepo;

    @Transactional
    public TaxDeductionRecord create(TaxDeductionRecordDTO dto) {
        var profile = profileRepo.findById(dto.getProfileId())
                .orElseThrow(() -> new RuntimeException("Profile not found: " + dto.getProfileId()));

        TaxDeductionRecord record = TaxDeductionRecord.builder()
                .profile(profile)
                .financialYear(dto.getFinancialYear())
                .assessmentYear(TaxDeductionRecord.deriveAssessmentYear(dto.getFinancialYear()))
                .month(dto.getMonth())
                .quarter(TaxDeductionRecord.deriveQuarter(dto.getMonth()))
                .taxDeducted(dto.getTaxDeducted())
                .submittedTo26as(dto.getSubmittedTo26as() != null ? dto.getSubmittedTo26as() : false)
                .submissionDate(dto.getSubmissionDate())
                .tanOfDeductor(dto.getTanOfDeductor())
                .description(dto.getDescription())
                .build();

        record = taxRepo.save(record);
        log.info("Tax deduction record created: id={}, FY={}, month={}", record.getId(), record.getFinancialYear(), record.getMonth());
        return record;
    }

    @Transactional
    public TaxDeductionRecord update(Long id, TaxDeductionRecordDTO dto) {
        TaxDeductionRecord record = taxRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Tax deduction record not found: " + id));

        record.setFinancialYear(dto.getFinancialYear());
        record.setAssessmentYear(TaxDeductionRecord.deriveAssessmentYear(dto.getFinancialYear()));
        record.setMonth(dto.getMonth());
        record.setQuarter(TaxDeductionRecord.deriveQuarter(dto.getMonth()));
        record.setTaxDeducted(dto.getTaxDeducted());
        record.setSubmittedTo26as(dto.getSubmittedTo26as() != null ? dto.getSubmittedTo26as() : record.getSubmittedTo26as());
        record.setSubmissionDate(dto.getSubmissionDate());
        record.setTanOfDeductor(dto.getTanOfDeductor());
        record.setDescription(dto.getDescription());

        return taxRepo.save(record);
    }

    @Transactional
    public List<TaxDeductionRecord> bulkCreate(TaxDeductionRecordDTO.BulkCreateRequest req) {
        var profile = profileRepo.findById(req.getProfileId())
                .orElseThrow(() -> new RuntimeException("Profile not found: " + req.getProfileId()));

        List<TaxDeductionRecord> records = new ArrayList<>();
        for (Integer month : req.getMonths()) {
            TaxDeductionRecord record = TaxDeductionRecord.builder()
                    .profile(profile)
                    .financialYear(req.getFinancialYear())
                    .assessmentYear(TaxDeductionRecord.deriveAssessmentYear(req.getFinancialYear()))
                    .month(month)
                    .quarter(TaxDeductionRecord.deriveQuarter(month))
                    .taxDeducted(req.getTaxDeducted())
                    .submittedTo26as(false)
                    .tanOfDeductor(req.getTanOfDeductor())
                    .description(req.getDescription())
                    .build();
            records.add(record);
        }
        records = taxRepo.saveAll(records);
        log.info("Bulk created {} tax deduction records for FY {}", records.size(), req.getFinancialYear());
        return records;
    }

    @Transactional
    public int markAsSubmitted(TaxDeductionRecordDTO.MarkSubmittedRequest req) {
        List<TaxDeductionRecord> records = taxRepo.findAllById(req.getIds());
        for (TaxDeductionRecord record : records) {
            record.setSubmittedTo26as(true);
            record.setSubmissionDate(req.getSubmissionDate());
        }
        taxRepo.saveAll(records);
        log.info("Marked {} tax records as submitted to 26AS", records.size());
        return records.size();
    }

    @Transactional(readOnly = true)
    public List<TaxDeductionRecord> getByProfileAndFinancialYear(Long profileId, String financialYear) {
        return taxRepo.findByProfileAndFinancialYear(profileId, financialYear);
    }

    @Transactional(readOnly = true)
    public List<TaxDeductionRecord> getPendingSubmissions(Long profileId) {
        return taxRepo.findPendingSubmissions(profileId);
    }

    @Transactional(readOnly = true)
    public List<TaxDeductionRecord> getAllByProfile(Long profileId) {
        return taxRepo.findAllActiveByProfile(profileId);
    }

    @Transactional
    public void delete(Long id) {
        TaxDeductionRecord record = taxRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Tax deduction record not found: " + id));
        record.setDeletedAt(LocalDateTime.now());
        taxRepo.save(record);
        log.info("Tax deduction record soft-deleted: id={}", id);
    }
}

