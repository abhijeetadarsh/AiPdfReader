# Fixing KSP Room Errors

## Issues Fixed

1. **Added @ColumnInfo annotations** to all entity classes to help Room/KSP understand the schema
2. **Enabled schema export** in AppDatabase (changed `exportSchema = false` to `exportSchema = true`)
3. **Added explicit imports** in AppDatabase instead of wildcard imports
4. **Added KSP configuration** in build.gradle.kts for Room processing

## Steps to Resolve KSP Errors

### 1. Clean Build (REQUIRED)
Run these commands in your terminal:

```bash
cd /home/machin3/AndroidStudioProjects/AiPdfReader
./gradlew clean
./gradlew build
```

Or in Android Studio:
- **Build → Clean Project**
- **Build → Rebuild Project**

### 2. Invalidate Caches (if clean doesn't work)
- **File → Invalidate Caches / Restart**
- Select **Invalidate and Restart**

### 3. Sync Gradle
- **File → Sync Project with Gradle Files**

## Why These Errors Occur

KSP (Kotlin Symbol Processing) needs to:
1. Process all Room annotations
2. Generate code for DAOs and entities
3. Cache the processed information

Sometimes the cache gets out of sync, especially when:
- Entities are added/modified
- Database schema changes
- KSP version updates

## Verification

After cleaning and rebuilding, you should see:
- Generated files in `app/build/generated/ksp/`
- No KSP errors in the build output
- Successful compilation

## If Errors Persist

1. Check that all entity classes have proper `@Entity` and `@PrimaryKey` annotations
2. Verify all DAO interfaces have `@Dao` annotation
3. Ensure AppDatabase has `@Database` annotation with all entities listed
4. Make sure `room-ktx` and `room-compiler` versions match
