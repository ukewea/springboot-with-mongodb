package com.example.fccb_table.entity;

import com.example.fccb_table.model.TargetRange;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "fccb_documents")
public class FccbDocument {
    @Id
    private ObjectId id;
    
    @Indexed(unique = true)
    private String fccbNo;
    
    private String definitionId;
    private List<TargetRange> table;
}