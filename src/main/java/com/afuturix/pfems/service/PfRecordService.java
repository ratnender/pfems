package com.afuturix.pfems.service;

import com.afuturix.pfems.dto.PfRecordDTO;
import com.afuturix.pfems.entity.PfRecord;
import com.afuturix.pfems.repository.PfRecordRepository;
import com.afuturix.pfems.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PfRecordService {

    private final PfRecordRepository pfRepo;
    private final UserProfileRepository profileRepo;

    @Transactional
    public PfRecord create(PfRecordDTO dto) {
        var profile = profileRepo.findById(dto.getProfileId())
                .orElseThrow(() -> new RuntimeException("Profile not found: " + dto.getProfileId()));

        BigDecimal vpf = dto.getVpfContribution() != null ? dto.getVpfContribution() : BigDecimal.ZERO;
        BigDecimal total = dto.getEmployeeContribution().add(dto.getEmployerContribution()).add(vpf);

        PfRecord record = PfRecord.builder()
                .profile(profile)
                .year(dto.getYear())
                .month(dto.getMonth())
                .employeeContribution(dto.getEmployeeContribution())
                .employerContribution(dto.getEmployerContribution())
                .vpfContribution(vpf)
                .totalContribution(total)
                .submittedToPassbook(dto.getSubmittedToPassbook() != null ? dto.getSubmittedToPassbook() : false)
                .submissionDate(dto.getSubmissionDate())
                .uanNumber(dto.getUanNumber())
                .description(dto.getDescription())
                .build();

        record = pfRepo.save(record);
        log.info("PF record created: id={}, year={}, month={}", record.getId(), record.getYear(), record.getMonth());
        return record;
    }

    @Transactional
    public PfRecord update(Long id, PfRecordDTO dto) {
        PfRecord record = pfRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("PF record not found: " + id));

        BigDecimal vpf = dto.getVpfContribution() != null ? dto.getVpfContribution() : BigDecimal.ZERO;
        BigDecimal total = dto.getEmployeeContribution().add(dto.getEmployerContribution()).add(vpf);

        record.setYear(dto.getYear());
        record.setMonth(dto.getMonth());
        record.setEmployeeContribution(dto.getEmployeeContribution());
        record.setEmployerContribution(dto.getEmployerContribution());
        record.setVpfContribution(vpf);
        record.setTotalContribution(total);
        record.setSubmittedToPassbook(dto.getSubmittedToPassbook() != null ? dto.getSubmittedToPassbook() : record.getSubmittedToPassbook());
        record.setSubmissionDate(dto.getSubmissionDate());
        record.setUanNumber(dto.getUanNumber());
        record.setDescription(dto.getDescription());

        return pfRepo.save(record);
    }

    @Transactional
    public List<PfRecord> bulkCreate(PfRecordDTO.BulkCreateRequest req) {
        var profile = profileRepo.findById(req.getProfileId())
                .orElseThrow(() -> new RuntimeException("Profile not found: " + req.getProfileId()));

        BigDecimal vpf = req.getVpfContribution() != null ? req.getVpfContribution() : BigDecimal.ZERO;
        BigDecimal total = req.getEmployeeContribution().add(req.getEmployerContribution()).add(vpf);

        List<PfRecord> records = new ArrayList<>();
        for (Integer month : req.getMonths()) {
            PfRecord record = PfRecord.builder()
                    .profile(profile)
                    .year(req.getYear())
                    .month(month)
                    .employeeContribution(req.getEmployeeContribution())
                    .employerContribution(req.getEmployerContribution())
                    .vpfContribution(vpf)
                    .totalContribution(total)
                    .submittedToPassbook(false)
                    .uanNumber(req.getUanNumber())
                    .description(req.getDescription())
                    .build();
            records.add(record);
        }
        records = pfRepo.saveAll(records);
        log.info("Bulk created {} PF records for year {}", records.size(), req.getYear());
        return records;
    }

    @Transactional
    public int markAsSubmitted(PfRecordDTO.MarkSubmittedRequest req) {
        List<PfRecord> records = pfRepo.findAllById(req.getIds());
        for (PfRecord record : records) {
            record.setSubmittedToPassbook(true);
            record.setSubmissionDate(req.getSubmissionDate());
        }
        pfRepo.saveAll(records);
        log.info("Marked {} PF records as submitted to passbook", records.size());
        return records.size();
    }

    @Transactional(readOnly = true)
    public List<PfRecord> getByProfileAndYear(Long profileId, Integer year) {
        return pfRepo.findByProfileAndYear(profileId, year);
    }

    @Transactional(readOnly = true)
    public List<PfRecord> getPendingSubmissions(Long profileId) {
        return pfRepo.findPendingSubmissions(profileId);
    }

    @Transactional(readOnly = true)
    public List<PfRecord> getAllByProfile(Long profileId) {
        return pfRepo.findAllActiveByProfile(profileId);
    }

    @Transactional
    public void delete(Long id) {
        PfRecord record = pfRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("PF record not found: " + id));
        record.setDeletedAt(LocalDateTime.now());
        pfRepo.save(record);
        log.info("PF record soft-deleted: id={}", id);
    }
}