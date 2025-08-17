package com.example.fccb_table.dto;

import com.example.fccb_table.model.TargetRange;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FccbDocumentDto {
    private String fccbNo;
    private String definitionId;
    private List<TargetRange> table;
}