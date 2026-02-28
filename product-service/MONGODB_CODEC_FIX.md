# MongoDB Codec Configuration Fix

## Problem Identified

The application failed at startup with:
```
CodecConfigurationException: Can't find a codec for class pl.altkom.asc.lab.micronaut.poc.product.service.domain.Product
```

## Root Cause

The domain classes (`Product`, `Cover`, `Question`) were using **BSON POJO annotations** from the MongoDB Java Driver:
- `@BsonCreator`
- `@BsonProperty`
- `@BsonDiscriminator`

These annotations work with MongoDB's POJO codec but are **not compatible** with Spring Data MongoDB Reactive's mapping framework.

## Solution Applied

### Files Modified (3 files)

1. **Product.java**
   - Removed: `@BsonDiscriminator`, `@BsonCreator`, `@BsonProperty` annotations
   - Added: `@Document(collection = "products")` - marks as MongoDB document
   - Added: `@Id` on code field - marks as document identifier
   - Simplified constructor (removed annotation parameters)

2. **Cover.java**
   - Removed: `@BsonCreator`, `@BsonProperty` annotations
   - Simplified constructor (removed annotation parameters)
   - No Spring annotations needed (embedded document)

3. **Question.java**
   - Removed: `@BsonDiscriminator` annotation
   - No Spring annotations needed (embedded document)

## Spring Data MongoDB Mapping

Spring Data MongoDB uses **convention-based mapping**:
- POJOs with getters/setters are automatically mapped
- Field names map directly to MongoDB field names
- `@Document` marks top-level collections
- `@Id` marks the document identifier
- Nested objects (Cover, Question) are embedded automatically

## Next Steps

1. **Rebuild the application:**
   ```powershell
   cd product-service
   mvn clean package
   ```

2. **Run the application:**
   ```powershell
   java -jar target\product-service-1.0.jar
   ```

3. **Expected Result:**
   - Application should start successfully
   - DataLoader should populate MongoDB with demo products
   - No CodecConfigurationException errors

## Lessons Learned

**Migration Pattern Established:**
- BSON POJO annotations → Spring Data MongoDB annotations
- `@BsonDiscriminator` → `@Document(collection = "name")`
- `@BsonCreator` + `@BsonProperty` → Simple constructor (no annotations)
- Top-level entities need `@Document` and `@Id`
- Embedded objects need no annotations

This pattern will be applied to all other services during migration.