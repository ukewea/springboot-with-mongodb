# MongoDB with Java - Essential Knowledge Guide

## Overview
This guide explains MongoDB integration with Java using Spring Boot and Spring Data MongoDB, based on the FCCB Document Management project.

## 1. Database & Collection Configuration

### Database Configuration
Location: `src/main/resources/application.properties`
```properties
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27018
spring.data.mongodb.database=fccb_db
```

**Your data is stored in:**
- **Database**: `fccb_db`
- **Host**: `localhost:27018` (Docker container)

### Collection Configuration
Location: `src/main/java/com/example/fccb_table/entity/FccbDocument.java`
```java
@Document(collection = "fccb_documents")
public class FccbDocument {
    // entity fields
}
```

**Your data is stored in collection**: `fccb_documents`

## 2. Primary Key Configuration

### Using MongoDB ObjectId as Primary Key (Recommended)

```java
@Document(collection = "fccb_documents")  // ← Collection name
public class FccbDocument {
    @Id
    private ObjectId id;                  // ← MongoDB auto-generated primary key
    
    @Indexed(unique = true)
    private String fccbNo;               // ← Business identifier with unique index
    
    private String definitionId;
    private List<TargetRange> table;
}
```

**Key Points:**
- `@Id` with `ObjectId` follows MongoDB best practices
- MongoDB automatically generates unique ObjectId values
- `fccbNo` is indexed as unique business identifier
- Repository type: `MongoRepository<FccbDocument, ObjectId>`
- Query by business key using custom repository methods

### Alternative: Custom Field as Primary Key

```java
@Document(collection = "fccb_documents")
public class FccbDocument {
    @Id
    private String fccbNo;               // ← Custom field as primary key
    private String definitionId;
    private List<TargetRange> table;
}
```

**When to use:**
- When business identifier is naturally unique
- Repository type: `MongoRepository<FccbDocument, String>`

## 3. MongoDB Document Structure

### Java Entity vs MongoDB Document

**Java Entity (with ObjectId):**
```java
public class FccbDocument {
    private ObjectId id;             // Auto-generated primary key
    private String fccbNo;          // Business identifier
    private String definitionId;
    private List<TargetRange> table;
}
```

**Actual MongoDB Document:**
```json
{
  "_id": ObjectId('68a151de4c9f2b566d0276ee'),  // Auto-generated ObjectId
  "fccbNo": "NEWTEST001",                       // Business identifier
  "definitionId": "DEF-OBJECTID",
  "table": [
    { "target1": 333, "target2": 444 },
    { "target1": 555, "target2": 666 }
  ],
  "_class": "com.example.fccb_table.entity.FccbDocument"  // Added by Spring
}
```

### Field Mapping:
- **Java**: `id` → **MongoDB**: `_id` (ObjectId)
- **Java**: `fccbNo` → **MongoDB**: `fccbNo` (indexed field)
- **Java**: `definitionId` → **MongoDB**: `definitionId`
- **Java**: `table` → **MongoDB**: `table` (nested array)
- **MongoDB adds**: `_class` (for type information)

### Legacy Structure (Custom ID):
```json
{
  "_id": "FCCB001",               // fccbNo as primary key
  "definitionId": "DEF002",
  "table": [...]
}
```

## 4. Spring Data MongoDB Repository

### Repository Interface (ObjectId)
```java
@Repository
public interface FccbDocumentRepository extends MongoRepository<FccbDocument, ObjectId> {
    // MongoRepository<EntityType, IDType>
    
    // Custom methods for business key queries
    Optional<FccbDocument> findByFccbNo(String fccbNo);
    boolean existsByFccbNo(String fccbNo);
}
```

### Built-in Methods Available:
- `findById(ObjectId id)` - Find document by ObjectId
- `save(FccbDocument doc)` - Insert or Update document
- `deleteById(ObjectId id)` - Delete document by ObjectId
- `findAll()` - Get all documents
- `existsById(ObjectId id)` - Check if document exists
- `count()` - Count total documents

### Custom Query Methods:
```java
public interface FccbDocumentRepository extends MongoRepository<FccbDocument, ObjectId> {
    // Query by business identifier
    Optional<FccbDocument> findByFccbNo(String fccbNo);
    boolean existsByFccbNo(String fccbNo);
    void deleteByFccbNo(String fccbNo);
    
    // Spring Data automatically implements these based on method names
    List<FccbDocument> findByDefinitionId(String definitionId);
    Optional<FccbDocument> findByFccbNoAndDefinitionId(String fccbNo, String definitionId);
    boolean existsByDefinitionId(String definitionId);
}
```

### Legacy Repository Interface (Custom ID)
```java
@Repository
public interface FccbDocumentRepository extends MongoRepository<FccbDocument, String> {
    // When using fccbNo as primary key
}
```

## 5. MongoDB Annotations Reference

| Annotation | Purpose | Example Usage |
|------------|---------|---------------|
| `@Document(collection="name")` | Define collection name | `@Document(collection = "fccb_documents")` |
| `@Id` | Primary key field | `@Id private String fccbNo;` |
| `@Field("name")` | Custom field name | `@Field("def_id") private String definitionId;` |
| `@Indexed` | Create database index | `@Indexed private String definitionId;` |
| `@CompoundIndex` | Composite index | `@CompoundIndex(def = "{'fccbNo': 1, 'definitionId': 1}")` |
| `@Transient` | Exclude from persistence | `@Transient private String tempField;` |
| `@CreatedDate` | Auto-set creation time | `@CreatedDate private LocalDateTime createdAt;` |

## 6. Service Layer Implementation

### Basic CRUD Operations (ObjectId)
```java
@Service
public class FccbDocumentService {
    
    private final FccbDocumentRepository repository;
    
    // Create or Update
    public FccbDocumentDto saveOrUpdate(FccbDocumentDto dto) {
        Optional<FccbDocument> existingDocument = repository.findByFccbNo(dto.getFccbNo());
        
        if (existingDocument.isPresent()) {
            // Update existing document (preserve ObjectId)
            FccbDocument existing = existingDocument.get();
            validateDefinitionIdImmutability(existing, dto);
            
            existing.setDefinitionId(dto.getDefinitionId());
            existing.setTable(dto.getTable());
            FccbDocument saved = repository.save(existing);
            return convertToDto(saved);
        } else {
            // Create new document (MongoDB generates ObjectId)
            FccbDocument entity = convertToEntity(dto);
            FccbDocument saved = repository.save(entity);
            return convertToDto(saved);
        }
    }
    
    // Read by business key
    public Optional<FccbDocumentDto> findByFccbNo(String fccbNo) {
        return repository.findByFccbNo(fccbNo)
                .map(this::convertToDto);
    }
    
    // Delete by business key
    public void deleteByFccbNo(String fccbNo) {
        Optional<FccbDocument> document = repository.findByFccbNo(fccbNo);
        document.ifPresent(doc -> repository.deleteById(doc.getId()));
    }
    
    private FccbDocument convertToEntity(FccbDocumentDto dto) {
        return new FccbDocument(
                null,  // ObjectId auto-generated by MongoDB
                dto.getFccbNo(),
                dto.getDefinitionId(),
                dto.getTable()
        );
    }
}
```

### Legacy Service Implementation (Custom ID)
```java
@Service
public class FccbDocumentService {
    
    // Read
    public Optional<FccbDocumentDto> findByFccbNo(String fccbNo) {
        return repository.findById(fccbNo)  // Direct lookup by custom ID
                .map(this::convertToDto);
    }
    
    // Delete
    public void deleteByFccbNo(String fccbNo) {
        repository.deleteById(fccbNo);  // Direct delete by custom ID
    }
}
```

## 7. Data Verification Commands

### Check Database and Collections:
```bash
# Show all databases
docker exec fccb-mongodb mongosh --eval "show dbs"

# Show collections in fccb_db
docker exec fccb-mongodb mongosh fccb_db --eval "show collections"

# Query documents
docker exec fccb-mongodb mongosh fccb_db --eval "db.fccb_documents.find().pretty()"

# Count documents
docker exec fccb-mongodb mongosh fccb_db --eval "db.fccb_documents.countDocuments()"
```

## 8. Connection Troubleshooting

### Common Issues:
1. **Port conflicts**: Default MongoDB port is 27017, but project uses 27018
2. **Database name**: Must match `application.properties` setting
3. **Collection name**: Must match `@Document(collection="...")` annotation

### Verification:
```java
// In your service, you can verify connection
@PostConstruct
public void checkConnection() {
    long count = repository.count();
    log.info("Connected to MongoDB. Document count: {}", count);
}
```

## 9. Best Practices

### Entity Design (ObjectId):
```java
@Document(collection = "fccb_documents")
@CompoundIndex(def = "{'fccbNo': 1, 'definitionId': 1}")
public class FccbDocument {
    @Id
    private ObjectId id;              // Auto-generated primary key
    
    @Indexed(unique = true)           // Business identifier
    private String fccbNo;
    
    @Indexed                          // For frequent queries
    private String definitionId;
    
    private List<TargetRange> table;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

### Legacy Entity Design (Custom ID):
```java
@Document(collection = "fccb_documents")
@CompoundIndex(def = "{'definitionId': 1, 'createdAt': -1}")
public class FccbDocument {
    @Id
    private String fccbNo;            // Custom field as primary key
    
    @Indexed
    private String definitionId;
    
    private List<TargetRange> table;
}
```

### Repository Naming:
- Use descriptive method names: `findByDefinitionIdOrderByCreatedAtDesc`
- Follow Spring Data conventions for automatic implementation
- Use `@Query` for complex queries when needed

### Service Layer:
- Keep business logic in service layer, not in entities
- Use DTOs for API communication
- Validate data before persistence
- Handle exceptions appropriately

## 10. Your Project Structure Summary

### Current Structure (ObjectId)
```
Database: fccb_db (localhost:27018)
└── Collection: fccb_documents
    └── Documents: Primary key = ObjectId, Business key = fccbNo
        ├── _id: ObjectId (auto-generated)
        ├── fccbNo: String (unique business identifier)
        ├── definitionId: String
        ├── table: Array of TargetRange objects
        └── _class: String (Spring metadata)
```

### Legacy Structure (Custom ID)
```
Database: fccb_db (localhost:27018)
└── Collection: fccb_documents
    └── Documents: Identified by fccbNo (mapped to _id)
        ├── _id: String (fccbNo)
        ├── definitionId: String
        ├── table: Array of TargetRange objects
        └── _class: String (Spring metadata)
```

## 11. Migration Considerations

### ObjectId vs Custom ID Comparison

| Aspect | ObjectId (Recommended) | Custom ID |
|--------|----------------------|-----------|
| **Primary Key** | Auto-generated ObjectId | Business field (fccbNo) |
| **Performance** | Optimized for MongoDB | Good for simple queries |
| **Uniqueness** | Guaranteed by MongoDB | Must ensure business logic |
| **Indexing** | Built-in index on _id | Custom unique index needed |
| **Best Practice** | ✅ MongoDB standard | ⚠️ Use when necessary |
| **Query Method** | `findByFccbNo(String)` | `findById(String)` |
| **Flexibility** | Business key can change | Business key is immutable |

### When to Use Each Approach:

**Use ObjectId when:**
- Following MongoDB best practices
- Need guaranteed unique primary keys
- Business identifiers might change
- Building new applications

**Use Custom ID when:**
- Business identifier is naturally unique and stable
- Migrating from relational databases
- Simple applications with minimal complexity

This structure provides a clean, type-safe way to work with MongoDB while letting Spring Data handle the complexity of database operations!