package com.financegov.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.financegov.dto.TaxRequestDTO;
import com.financegov.dto.TaxResponseDTO;
import com.financegov.enums.TaxStatus;
import com.financegov.exceptions.EntityNotFoundException;
import com.financegov.exceptions.ResourceNotFoundException;
import com.financegov.model.CitizenBusiness;
import com.financegov.model.TaxRecord;
import com.financegov.repository.CitizenBusinessRepository;
import com.financegov.repository.TaxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor // Automatically injects final fields via constructor
public class TaxationServiceImpl implements TaxationService {

    private final TaxRepository taxRepository; // Repository for tax data
    private final CitizenBusinessRepository citizenRepository; // Repository for external module data

    @Override
    public TaxResponseDTO findById(Long taxId) {
        // Fetches record and throws custom exception if ID is missing
        TaxRecord record = taxRepository.findById(taxId)
                .orElseThrow(() -> new ResourceNotFoundException("Tax record not found: " + taxId));
        return mapToResponse(record); // Converts entity to DTO for ModelMapper compatibility
    }

    @Override
    @Transactional
    public TaxRecord createTaxRecord(TaxRequestDTO request) {
        // Validates if the Citizen exists in the registration module
        CitizenBusiness citizen = citizenRepository.findById(request.getEntityId())
                .orElseThrow(() -> new EntityNotFoundException("Entity ID " + request.getEntityId() + " not found"));

        TaxRecord taxRecord = new TaxRecord();
        taxRecord.setCitizenBusiness(citizen); // Links to citizen
        taxRecord.setYear(request.getYear()); // Sets fiscal year
        taxRecord.setAmount(request.getAmount()); // Sets tax amount
        taxRecord.setStatus(TaxStatus.PENDING); // Defaults to pending
        return taxRepository.save(taxRecord); // Saves to database
    }

    @Override
    public List<TaxRecord> getAllTaxRecords() {
        return taxRepository.findAll(); // Returns all records for admin view
    }

    @Override
    public TaxResponseDTO getTaxRecordByTaxId(Long taxId) {
        return findById(taxId); // Reuses the findById logic
    }

    @Override
    @Transactional
    public List<TaxRecord> verifyTaxRecordsByEntity(Long entityId, TaxStatus newStatus) {
        // Finds all taxes for one person using the custom repository method
        List<TaxRecord> records = taxRepository.findByCitizenBusiness_EntityId(entityId);
        if (records.isEmpty()) throw new ResourceNotFoundException("No records for Entity: " + entityId);
        records.forEach(r -> r.setStatus(newStatus)); // Updates all statuses
        return taxRepository.saveAll(records); // Persists all changes
    }

    @Override
    @Transactional
    public TaxRecord verifySingleTaxRecord(Long taxId, TaxStatus newStatus) {
        // Updates a specific filing status
        TaxRecord record = taxRepository.findById(taxId)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found: " + taxId));
        record.setStatus(newStatus);
        return taxRepository.save(record);
    }

    private TaxResponseDTO mapToResponse(TaxRecord record) {
        // Manually maps entity to DTO to ensure data consistency
        return TaxResponseDTO.builder()
                .taxId(record.getTaxId())
                .entityId(record.getCitizenBusiness().getEntityId())
                .year(record.getYear())
                .amount(record.getAmount())
                .status(record.getStatus())
                .build();
    }
}