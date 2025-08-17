package com.example.fccb_table.entity;

import com.example.fccb_table.model.TargetRange;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "fccb_documents")
public class FccbDocument {
    @Id
    private String fccbNo;
    private String definitionId;
    private List<TargetRange> table;
}