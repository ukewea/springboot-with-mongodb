package com.example.fccb_table.repository;

import com.example.fccb_table.entity.FccbDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FccbDocumentRepository extends MongoRepository<FccbDocument, String> {
}