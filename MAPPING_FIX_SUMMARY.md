# Summary: One-to-One Mapping Between User and UserProfile

## ✅ What Was Fixed

### Problem:
- `ObjectOptimisticLockingFailureException` was occurring during user initialization
- Incorrect one-to-one mapping configuration causing version conflicts
- Bidirectional mapping was causing Hibernate to try to merge detached entities

### Solution:
- Created proper **unidirectional** one-to-one relationship
- User is the **parent** entity
- UserProfile is the **child** entity
- Shared primary key strategy using `@PrimaryKeyJoinColumn`

---

## 📝 Changes Made

### 1. **User.java** (Parent Entity)
```java
// BEFORE (Incorrect)
@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
@JoinColumn(name = "user_id", inverseJoinColumns = @JoinColumn(name = "username"))
private UserProfile userProfile;

// AFTER (Correct)
@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
@PrimaryKeyJoinColumn
private UserProfile userProfile;
```

### 2. **UserProfile.java** (Child Entity)
```java
// BEFORE (Incorrect - Bidirectional)
@Id
private String username;

@MapsId
@OneToOne
@JoinColumn(name = "username")
private User user;

// AFTER (Correct - Unidirectional)
@Id
private String username;
// No reference to User - cleaner design!
```

### 3. **DataInitializer.java**
```java
// BEFORE
private void createUserIfNotExists(...) {
    // Manual cleanup of orphaned profiles
    UserProfile orphanedProfile = userProfileRepository.findByUsername(username);
    if (orphanedProfile != null) {
        userProfileRepository.delete(orphanedProfile);
    }
    // ... rest of code
}

// AFTER
@Transactional
private void createUserIfNotExists(...) {
    // Clean, simple approach - cascade handles everything
    User user = new User();
    UserProfile profile = new UserProfile();
    user.setUserProfile(profile);
    userRepository.save(user); // Profile is saved automatically!
}
```

---

## 🎯 How to Use

### Creating a User with Profile:
```java
User user = new User();
user.setUsername("john");
user.setPassword(encoder.encode("password"));

UserProfile profile = new UserProfile();
profile.setUsername("john"); // Must match user's username
profile.setFullName("John Doe");
profile.setEmail("john@example.com");

user.setUserProfile(profile);
userRepository.save(user); // Saves both user and profile!
```

### Accessing UserProfile:
```java
User user = userRepository.findById("john").orElse(null);
if (user != null && user.getUserProfile() != null) {
    String email = user.getUserProfile().getEmail();
    String name = user.getUserProfile().getFullName();
}
```

### Updating UserProfile:
```java
User user = userRepository.findById("john").orElse(null);
user.getUserProfile().setEmail("newemail@example.com");
userRepository.save(user); // Updates profile automatically!
```

### Deleting a User:
```java
userRepository.deleteById("john"); // Deletes both user and profile!
```

---

## 🗄️ Database Schema

```sql
user
├── username (PK)
├── password
└── enabled

user_profile
├── username (PK, FK → user.username)
├── payroll_number
├── full_name
├── email
└── ... (other fields)
```

---

## 🚀 Next Steps

1. **Build the project**: `mvn clean compile`
2. **Run tests**: `mvn test` (optional)
3. **Start the application**: The DataInitializer will create users properly
4. **If database issues persist**: Run `cleanup_database.sql` to clean existing data

---

## ✨ Benefits

✅ **No more optimistic locking errors**  
✅ **Cleaner code** - unidirectional relationship  
✅ **Automatic cascade** - no manual profile management  
✅ **Data integrity** - foreign key constraint ensures consistency  
✅ **Single source of truth** - User owns the relationship  

---

## 📞 Troubleshooting

### If you still see errors after changes:

1. **Clean the project**:
   ```bash
   mvn clean
   ```

2. **Drop the tables and let Hibernate recreate them**:
   ```sql
   DROP TABLE IF EXISTS comment;
   DROP TABLE IF EXISTS quarterly_progress;
   DROP TABLE IF EXISTS user_authority;
   DROP TABLE IF EXISTS user_profile;
   DROP TABLE IF EXISTS user;
   DROP TABLE IF EXISTS authority;
   ```

3. **Restart the application** - DataInitializer will recreate everything

---

**Files Modified:**
- ✅ `User.java`
- ✅ `UserProfile.java`  
- ✅ `DataInitializer.java`

**Build Status:** ✅ **BUILD SUCCESS**
