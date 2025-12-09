# Proximity Service Analysis & Fixes

## Issue Summary
Your complaint at **Dhanbad (23.7951°N, 86.4304°E)** shows:
- ❌ **No critical tags** 
- ✓ **Low proximity score** (0.207) 

## Why No Critical Tags?

### Root Cause
Critical tags require finding amenities **within 400 meters**:
- `NEAR_SCHOOL` - if school < 400m away
- `NEAR_HOSPITAL` - if hospital < 400m away
- `NEAR_COLLEGE` / `NEAR_UNIVERSITY` - if either < 400m away

The proximity service didn't find any of these amenities within that range, so no tags were assigned.

### Why Amenities Weren't Found

The original implementation had **3 critical flaws**:

#### 1. **Wrong Query Format (FIXED)**
```java
// ❌ OLD - Text search that doesn't work
String query = "school near 23.7951,86.4304"

// ✅ NEW - Proper Overpass API with radius search
node["amenity"="school"](around:2000,23.7951,86.4304);
```

#### 2. **Wrong OSM Tags (FIXED)**
```java
// ❌ OLD - These don't exist as OSM amenity tags
amenity="college"      // Not standard in OpenStreetMap
amenity="university"   // Need this instead

// ✅ NEW - Proper mapping
"college" → "university"  // OSM uses university for both
"school" → "school"       // Correct
"hospital" → "hospital"   // Correct
```

#### 3. **Too Small Search Area (FIXED)**
```java
// ❌ OLD - Only 1km search radius (very limited)
around:1000

// ✅ NEW - Expanded to 2km search radius
around:2000
```

## What Changed

### Updated NominatimService

**New Features:**
1. **Multi-step search strategy:**
   - Primary: Overpass API (faster, more accurate for OSM data)
   - Fallback: Nominatim with bounded viewbox (~5km)
   - Last resort: Nominatim unbounded search

2. **Proper OSM tag mapping:**
   ```java
   private String mapKeywordToOsmTag(String keyword) {
       return switch (keyword.toLowerCase()) {
           case "college" -> "university";  // OSM standard
           case "school" -> "school";
           case "hospital" -> "hospital";
           case "university" -> "university";
           default -> keyword.toLowerCase();
       };
   }
   ```

3. **Expanded search area:**
   - Overpass: 2000m radius (was 1000m)
   - Nominatim viewbox: ~5km (was ~2.2km)

4. **Rate limiting:**
   - Respects Nominatim's 1 request/second limit

5. **Better error handling & logging:**
   - Detailed debug logs to track search results
   - Graceful fallbacks between APIs

## Location Analysis: Dhanbad (23.7951°N, 86.4304°E)

This is a **mining area in eastern India**. The current score of **0.207** suggests:
- No major institutions (school/hospital/college) within 400m
- Perhaps some basic amenities further out
- Industrial/residential area

## Testing Your Complaint

To verify the fixes work:

1. **Check logs** when creating/updating a complaint:
   ```
   Evaluating proximity for location: lat=23.7951, lon=86.4304
   Searching for school (OSM tag: school) using Overpass API
   Found X results for school via Overpass
   Proximity evaluation result: tags=[...], score=Y
   ```

2. **Expected outcomes:**
   - If amenities found within 400m → Tags like `NEAR_SCHOOL` appear
   - If any tags found → `CRITICAL_ZONE` tag added automatically
   - Proximity score increases based on distance

## Severity Calculation

```java
double score = proximityScore;  // e.g., 0.207

IssueSeverity severity =
    score >= 0.50 ? HIGH :      // 50+ proximity score
    score >= 0.20 ? MEDIUM :    // 20-49 proximity score
    LOW;                        // < 20 proximity score
```

For your complaint: **0.207 → MEDIUM** severity ✓

## Next Steps

1. ✅ Rebuild project: `./mvnw clean compile`
2. 🚀 Restart Spring Boot application
3. 📍 Create/update complaints and monitor logs
4. 📊 Verify proximity tags and scores appear for locations near amenities

## API Services Used

- **Overpass API**: https://overpass-api.de (Primary, for OSM data)
- **Nominatim**: https://nominatim.openstreetmap.org (Fallback, general search)
- **Haversine Formula**: Distance calculation between coordinates

---

**Updated**: December 9, 2025
**Components Modified**: NominatimService.java, ProximityService.java, OverpassResponse.java
