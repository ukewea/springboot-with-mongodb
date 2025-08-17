package com.example.fccb_table.controller;

import com.example.fccb_table.dto.FccbDocumentDto;
import com.example.fccb_table.service.FccbDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/fccb")
@RequiredArgsConstructor
public class FccbDocumentController {
    
    private final FccbDocumentService service;
    
    @GetMapping("/{fccbNo}")
    public ResponseEntity<FccbDocumentDto> readDocument(@PathVariable String fccbNo) {
        return ResponseEntity.ok(service.findByFccbNo(fccbNo)
                .orElse(new FccbDocumentDto(fccbNo, null, new ArrayList<>())));
    }
    
    @PutMapping("/{fccbNo}")
    public ResponseEntity<?> writeDocument(
            @PathVariable String fccbNo,
            @RequestBody FccbDocumentDto document) {
        try {
            document.setFccbNo(fccbNo);
            FccbDocumentDto saved = service.saveOrUpdate(document);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}