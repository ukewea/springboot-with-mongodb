package com.example.fccb_table.repository;

import com.example.fccb_table.entity.FccbDocument;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FccbDocumentRepository extends MongoRepository<FccbDocument, ObjectId> {
    Optional<FccbDocument> findByFccbNo(String fccbNo);
    boolean existsByFccbNo(String fccbNo);
}