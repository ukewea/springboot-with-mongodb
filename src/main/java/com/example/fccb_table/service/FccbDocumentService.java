package com.example.fccb_table.service;

import com.example.fccb_table.dto.FccbDocumentDto;
import com.example.fccb_table.entity.FccbDocument;
import com.example.fccb_table.repository.FccbDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FccbDocumentService {
    
    private final FccbDocumentRepository repository;
    
    public Optional<FccbDocumentDto> findByFccbNo(String fccbNo) {
        return repository.findById(fccbNo)
                .map(this::convertToDto);
    }
    
    public FccbDocumentDto saveOrUpdate(FccbDocumentDto dto) {
        Optional<FccbDocument> existingDocument = repository.findById(dto.getFccbNo());
        
        if (existingDocument.isPresent()) {
            FccbDocument existing = existingDocument.get();
            if (existing.getDefinitionId() != null && 
                !existing.getDefinitionId().equals(dto.getDefinitionId())) {
                throw new IllegalArgumentException(
                    String.format("Cannot change definitionId for fccbNo '%s'. " +
                                "Existing definitionId: '%s', Attempted: '%s'", 
                                dto.getFccbNo(), existing.getDefinitionId(), dto.getDefinitionId())
                );
            }
        }
        
        FccbDocument entity = convertToEntity(dto);
        FccbDocument saved = repository.save(entity);
        return convertToDto(saved);
    }
    
    private FccbDocumentDto convertToDto(FccbDocument entity) {
        return new FccbDocumentDto(
                entity.getFccbNo(),
                entity.getDefinitionId(),
                entity.getTable()
        );
    }
    
    private FccbDocument convertToEntity(FccbDocumentDto dto) {
        return new FccbDocument(
                dto.getFccbNo(),
                dto.getDefinitionId(),
                dto.getTable()
        );
    }
}