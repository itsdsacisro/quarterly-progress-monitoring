# Fix: existsByQuarterStartDateAndEgd Not Working

## Problem

The repository method `existsByQuarterStartDateAndEgd(quarterStartDate, coordinator.getDivisionEgd())` was not working correctly because the `egd` field was never being set when creating or updating `QuarterlyProgress` records.

## Root Cause

In `CoordinatorController.java`, the `save` method was setting the `division` field but **not** the `egd` field:

```java
// BEFORE (Incorrect)
quarterlyProgress.setDivision(coordinator.getDivisionEgd());
// egd field was never set!
```

The `QuarterlyProgress` entity has two separate fields:
- `private String egd;`
- `private String division;`

The repository method `existsByQuarterStartDateAndEgd` queries the `egd` field, but since it was always `null`, the method always returned `false`.

## Solution

Updated the `save` method in `CoordinatorController.java` to set **both** fields:

```java
// AFTER (Correct)
quarterlyProgress.setEgd(coordinator.getDivisionEgd());
quarterlyProgress.setDivision(coordinator.getDivisionEgd());
```

This was done in **two places**:
1. When creating a new record (`else` block)
2. When updating an existing record (`if` block)

## Changes Made

**File**: `CoordinatorController.java`

### Location 1: Updating Existing Record
```java
if (quarterlyProgress.getId() != null) {
    QuarterlyProgress existing = quarterlyProgressRepository.findById(quarterlyProgress.getId()).orElseThrow();
    quarterlyProgress.setSubmitDateTime(existing.getSubmitDateTime());
    quarterlyProgress.setQuarter(existing.getQuarter());
    quarterlyProgress.setQuarterYear(Long.valueOf(LocalDate.now().getYear()));
    quarterlyProgress.setQuarterStartDate(quarterStartDate);
    quarterlyProgress.setEgd(coordinator.getDivisionEgd());        // ✅ ADDED
    quarterlyProgress.setDivision(coordinator.getDivisionEgd());
    if (existing.getStatus() == QPRStatus.REFERBACK) {
        quarterlyProgress.setCorrectedDateTime(LocalDateTime.now());
    }
}
```

### Location 2: Creating New Record
```java
else {
    quarterlyProgress.setSubmitDateTime(LocalDateTime.now());
    quarterlyProgress.setQuarter(currentSetting.getCurrentQuarterNo());
    quarterlyProgress.setQuarterStartDate(quarterStartDate);
    quarterlyProgress.setQuarterYear(Long.valueOf(LocalDate.now().getYear()));
    quarterlyProgress.setEgd(coordinator.getDivisionEgd());        // ✅ ADDED
    quarterlyProgress.setDivision(coordinator.getDivisionEgd());
}
```

## How It Works Now

1. **When creating a new report**: Both `egd` and `division` fields are set
2. **When checking if report exists**: `existsByQuarterStartDateAndEgd` now correctly finds records
3. **Duplicate prevention**: The system will now properly prevent creating duplicate reports for the same quarter and division

## Testing

To verify the fix:

1. **Create a new quarterly progress report** for a division
2. **Try to create another report** for the same quarter and division
3. **Expected result**: You should see the error message: 
   > "A report for this quarter and division already exists. You cannot create another report for the same quarter."

## Database Verification

You can verify in the database that the `egd` field is now being populated:

```sql
SELECT id, egd, division, quarter_start_date, status 
FROM quarterly_progress;
```

Both `egd` and `division` columns should have values (previously `egd` would be `NULL`).

---

**Status**: ✅ **FIXED**  
**Files Modified**: `CoordinatorController.java`  
**Build Status**: ✅ No compilation errors
