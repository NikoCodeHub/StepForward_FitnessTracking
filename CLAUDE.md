# CLAUDE.md - StepForward Fitness Tracking Application

## Project Overview

**StepForward** is a native Android fitness tracking application that monitors daily step activity, provides achievement-based gamification, and enables users to track their health metrics. The application is written entirely in Kotlin and follows modern Android development best practices.

**Key Metrics:**
- **Language:** Kotlin (100%)
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 34 (Android 14)
- **Source Files:** 42 main files
- **Test Code:** ~5,100 lines
- **Package:** com.tracking.stepforward

## Architecture

### Layered Architecture (4 Layers)

The application follows a clean, layered MVVM architecture with clear separation of concerns:

```
┌─────────────────────────────────────────┐
│  UI Layer (MVVM)                        │
│  - Fragments (Home, History, Settings)  │
│  - ViewModels (lifecycle-aware)         │
│  - Activities (MainActivity + Settings) │
└────────────┬────────────────────────────┘
             │ LiveData / Commands
┌────────────▼────────────────────────────┐
│  Controller Layer                       │
│  - DailyActivityController              │
│  - FitnessMilestoneController           │
│  - UserPreferenceController             │
└────────────┬────────────────────────────┘
             │ Business Logic
┌────────────▼────────────────────────────┐
│  Service/Manager Layer                  │
│  - ActivityTrackingManager              │
│  - FitnessRewardManager                 │
│  - UserSettingsManager                  │
│  - StepApiService (Retrofit)            │
└────────────┬────────────────────────────┘
             │ Data Operations
┌────────────▼────────────────────────────┐
│  Data Layer (Repository Pattern)        │
│  - Repositories (3)                     │
│  - Room DAOs (3)                        │
│  - Room Databases (3)                   │
└─────────────────────────────────────────┘
```

### Package Structure

```
com.tracking.stepforward/
├── controller/              # Business logic controllers
│   ├── DailyActivityController.kt
│   ├── FitnessMilestoneController.kt
│   ├── UserPreferenceController.kt
│   └── I*Controller.kt      # Interface definitions
│
├── data/                    # Data layer (Room entities, DAOs, databases)
│   ├── dailyActivity/
│   │   ├── DailyActivityRecord.kt
│   │   ├── DailyActivityDao.kt
│   │   └── DailyActivityDatabase.kt
│   ├── fitnessMilestones/
│   │   ├── FitnessMilestone.kt
│   │   ├── FitnessMilestoneDao.kt
│   │   └── FitnessMilestoneDatabase.kt
│   └── userProfile/
│       ├── UserFitnessProfile.kt
│       ├── UserFitnessProfileDao.kt
│       └── UserFitnessProfileDatabase.kt
│
├── repository/              # Repository pattern implementations
│   ├── DailyActivityRepository.kt
│   ├── FitnessMilestoneRepository.kt
│   ├── UserFitnessProfileRepository.kt
│   └── I*Repository.kt      # Interface definitions
│
├── service/                 # Service layer (managers, API services)
│   ├── ActivityTrackingManager.kt
│   ├── FitnessRewardManager.kt
│   ├── UserSettingsManager.kt
│   ├── StepApiService.kt
│   ├── PebblesInteractionManager.kt
│   └── I*Manager.kt         # Interface definitions
│
├── ui/                      # UI layer (fragments, viewmodels)
│   ├── home/
│   │   ├── HomeFragment.kt
│   │   └── HomeViewModel.kt
│   ├── history/
│   │   ├── HistoryFragment.kt
│   │   └── HistoryViewModel.kt
│   ├── settings/
│   │   ├── SettingsFragment.kt
│   │   ├── SettingsViewModel.kt
│   │   └── activities/      # Settings sub-screens
│   └── pebblesInteraction/
│
└── MainActivity.kt          # Single-activity navigation host
```

## Key Technologies & Frameworks

### Core Android
- **Navigation Component:** Single-activity architecture with bottom navigation
- **ViewBinding:** Enabled for type-safe view access
- **LiveData:** Reactive data observation
- **ViewModel:** Lifecycle-aware data holders
- **Room Database:** Local persistence (3 separate databases)
- **SharedPreferences:** Simple key-value storage
- **Sensor API:** Step counter sensor integration
- **WorkManager:** Background task scheduling

### Networking
- **Retrofit 2.9.0:** REST API client
- **OkHttp 4.12.0:** HTTP client
- **Gson 2.10.1:** JSON serialization
- **Logging Interceptor:** Network debugging

### Testing
- **JUnit 4.13.2:** Test framework
- **MockK 1.13.8:** Kotlin mocking
- **Mockito 5.5.0:** Java mocking (legacy)
- **Espresso 3.6.1:** UI testing
- **Robolectric 4.11.1:** Android context in unit tests
- **Truth 1.4.4:** Fluent assertions
- **Arch Core Testing:** LiveData testing utilities
- **Room Testing:** In-memory database testing

### Build System
- **Gradle 8.7.2:** Build automation
- **Kotlin DSL:** build.gradle.kts
- **KAPT:** Annotation processing for Room
- **Version Catalog:** libs.versions.toml (centralized dependency management)

## Core Features

### 1. Step Tracking
- Real-time step counting via Android Sensor API (TYPE_STEP_COUNTER)
- Automatic calorie calculation (0.04 cal/step)
- Automatic distance calculation (0.75m/step)
- Daily reset at midnight
- Persistent storage in SharedPreferences + Room database

### 2. Achievement System
- Multi-level achievements based on:
  - Daily steps (1K, 5K, 10K, etc.)
  - Streaks (3-day, 7-day, 30-day)
  - Goal completion (daily/weekly/monthly)
- Automatic unlock with notifications
- Level progression (1 level per 2 achievements)
- Timestamp tracking for unlocked achievements

### 3. User Profile Management
- Health metrics: age, weight, height, blood type
- BMI calculation with category classification
- Profile completeness validation
- First/last name tracking

### 4. Goal Setting
- Customizable daily/weekly/monthly goals
- Default: 10,000 daily / 70,000 weekly / 300,000 monthly
- Goal validation logic
- Dynamic achievement requirements

### 5. Historical Analytics
- Multi-timeframe views:
  - **Today:** Hourly breakdown
  - **Week:** Daily breakdown
  - **Month:** Daily breakdown
  - **Year:** Monthly breakdown
  - **All-time:** Yearly breakdown
- Formatted numbers with thousand separators
- Chart data preparation for visualization

### 6. Server Integration
- Step data upload to leaderboard server
- Retrofit-based REST API
- Error handling with user feedback
- ngrok.io test server support

### 7. Pebbles Mascot System
- Motivational popup dialogs
- Message types: WELCOME, WELCOME_BACK, ACHIEVEMENT, LEVEL_UP
- Personalized messages with user data
- Fragment-based dialog system

## Code Conventions

### Naming Conventions

**Interfaces:** I-prefix pattern
```kotlin
interface IDailyActivityController
interface IActivityTrackingManager
interface IFitnessRewardManager
```

**Data Classes:** Domain-specific names
```kotlin
data class DailyActivityRecord(...)
data class FitnessMilestone(...)
data class UserFitnessProfile(...)
```

**ViewModels:** Fragment name + ViewModel suffix
```kotlin
class HomeViewModel : ViewModel()
class HistoryViewModel : ViewModel()
```

**Controllers:** Domain + Controller suffix
```kotlin
class DailyActivityController(...)
class FitnessMilestoneController(...)
```

### Documentation Style

**Language:** German (KDoc)
**Format:** Comprehensive class and method documentation

```kotlin
/**
 * Controller-Klasse zur Verwaltung der Schrittzählung.
 * Verwendet die Android-Sensor-API, um Schritte zu erfassen und zu zählen.
 *
 * @param context Der Android-Kontext für Zugriff auf Systemdienste
 * @param stepManager Manager für die Persistierung der Schrittdaten
 * @return Boolean-Wert, der den Erfolg der Operation anzeigt
 */
```

**AI Assistant Guidelines for Documentation:**
- **ALWAYS** write documentation in German (not English)
- Include @param tags for all parameters
- Include @return tags for return values
- Provide detailed class-level documentation
- Explain the "why" not just the "what"

### Kotlin Best Practices

**1. Data Classes for DTOs:**
```kotlin
data class DailyActivityRecord(
    val id: Long,
    val timestamp: Long,
    val steps: Int,
    val calories: Float,
    val distance: Float
)
```

**2. Suspend Functions for Async:**
```kotlin
suspend fun uploadSteps(name: String, steps: Int): Pair<Boolean, String> {
    return withContext(Dispatchers.IO) {
        // Network operation
    }
}
```

**3. LiveData Encapsulation:**
```kotlin
private val _steps = MutableLiveData<Int>()
val steps: LiveData<Int> = _steps
```

**4. Companion Object for Singletons:**
```kotlin
companion object {
    @Volatile
    private var INSTANCE: DailyActivityDatabase? = null

    fun getDatabase(context: Context): DailyActivityDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(...)
            INSTANCE = instance
            instance
        }
    }
}
```

**5. Interface-Based Design:**
```kotlin
class ActivityTrackingManager(
    private val dao: DailyActivityDao
) : IActivityTrackingManager {
    // Implementation
}
```

**6. Error Handling with Return Types:**
```kotlin
// Return Pair<Boolean, String> for status + message
suspend fun uploadSteps(...): Pair<Boolean, String> {
    return try {
        val response = api.uploadSteps(...)
        if (response.isSuccessful) {
            Pair(true, "Success message")
        } else {
            Pair(false, "Error message")
        }
    } catch (e: Exception) {
        Pair(false, "Exception: ${e.message}")
    }
}
```

### Logging Strategy

**Format:**
```kotlin
private val TAG = "ComponentName"
Log.d(TAG, "Descriptive message")
Log.e(TAG, "Error message", exception)
```

**Use Cases:**
- `Log.d()` - Debug information
- `Log.e()` - Errors and exceptions
- `Log.i()` - Important events
- Include TAG for filtering in Logcat

## Database Design

### Three Separate Room Databases

#### 1. DailyActivityDatabase
**Purpose:** Step tracking and daily activity records

**Entity:**
```kotlin
@Entity(tableName = "step_data")
data class DailyActivityRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val steps: Int,
    val calories: Float,
    val distance: Float
)
```

**Key Queries:**
- `getStepsForDateRange(startDate, endDate)`
- `getTotalSteps()`
- `getStepsByHour/Day/Month/Year()`
- Aggregation functions (SUM, GROUP BY)

**Version:** 2 (destructive migration strategy)

#### 2. FitnessMilestoneDatabase
**Purpose:** Achievement tracking system

**Entity:**
```kotlin
@Entity(tableName = "achievements")
data class FitnessMilestone(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val requiredSteps: Int,
    val iconResId: Int,
    val level: Int,
    val isUnlocked: Boolean = false,
    val unlockedDate: Long? = null
)
```

**Key Queries:**
- `getAllAchievements()`
- `getLockedAchievements()`
- `getUnlockedAchievements()`
- `updateAchievement()`

#### 3. UserFitnessProfileDatabase
**Purpose:** User health profile

**Entity:**
```kotlin
@Entity(tableName = "health_details")
data class UserFitnessProfile(
    @PrimaryKey val id: Int = 1,  // Singleton entity
    val firstName: String,
    val lastName: String,
    val age: Int,
    val weight: Double,
    val height: Double,
    val bloodType: String
)
```

**Design:** Single-row table (id always = 1)

### Database Access Pattern

```kotlin
// Always use repository layer
class SomeRepository(private val dao: SomeDao) : ISomeRepository {

    override suspend fun getData(): List<Data> = withContext(Dispatchers.IO) {
        dao.getAllData()
    }

    override suspend fun insertData(data: Data) = withContext(Dispatchers.IO) {
        dao.insert(data)
    }
}
```

## Testing Strategy

### Test Structure

```
androidTest/kotlin/com/tracking/stepforward/
├── controller/              # Controller unit tests
├── data/                    # DAO and entity tests
├── service/                 # Service/manager tests
├── ui/                      # ViewModel and UI tests
├── integration/             # Integration tests
└── e2e/                     # End-to-end tests
```

### Testing Patterns

**1. LiveData Testing:**
```kotlin
@get:Rule
val instantTaskExecutorRule = InstantTaskExecutorRule()

@Test
fun testLiveData() {
    val observer = Observer<Int> { value ->
        // Assert value
    }
    viewModel.data.observeForever(observer)
    // Trigger action
    viewModel.data.removeObserver(observer)
}
```

**2. Coroutines Testing:**
```kotlin
@Test
fun testSuspendFunction() = runTest {
    val result = repository.getData()
    assertThat(result).isNotNull()
}
```

**3. Room Testing:**
```kotlin
@Before
fun createDb() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, Database::class.java)
        .allowMainThreadQueries()
        .build()
    dao = database.dao()
}
```

**4. MockK Usage:**
```kotlin
@Test
fun testWithMock() {
    val mockManager = mockk<IActivityTrackingManager>()
    coEvery { mockManager.saveSteps(any()) } returns true

    val controller = DailyActivityController(context, mockManager)
    // Test logic

    coVerify { mockManager.saveSteps(any()) }
}
```

**5. End-to-End Testing:**
- See `/androidTest/kotlin/.../e2e/StepForwardEndToEndTest.kt`
- Tests complete user workflows
- Multi-day step tracking simulation
- Achievement unlock validation
- Full app lifecycle testing

### Running Tests

```bash
# Run all unit tests
./gradlew test

# Run all instrumented tests
./gradlew connectedAndroidTest

# Run specific test class
./gradlew test --tests "*.DailyActivityControllerTest"

# Run with coverage
./gradlew testDebugUnitTest jacocoTestReport
```

## Development Workflow

### Common Tasks

#### Adding a New Feature

1. **Define Interface** (if applicable)
```kotlin
interface INewFeatureManager {
    suspend fun performAction(): Boolean
}
```

2. **Implement Service/Manager**
```kotlin
class NewFeatureManager(
    private val dao: NewFeatureDao
) : INewFeatureManager {
    override suspend fun performAction(): Boolean {
        // Implementation
    }
}
```

3. **Create Controller** (if needed)
```kotlin
class NewFeatureController(
    private val manager: INewFeatureManager
) : INewFeatureController {
    // Business logic
}
```

4. **Update ViewModel**
```kotlin
class FeatureViewModel : ViewModel() {
    private val controller = NewFeatureController(...)

    fun triggerAction() {
        viewModelScope.launch {
            controller.performAction()
        }
    }
}
```

5. **Update UI**
```kotlin
class FeatureFragment : Fragment() {
    private lateinit var viewModel: FeatureViewModel

    override fun onViewCreated(...) {
        viewModel.data.observe(viewLifecycleOwner) { data ->
            // Update UI
        }
    }
}
```

6. **Write Tests**
- Unit tests for controller
- Integration tests for manager
- UI tests for fragment
- E2E tests for complete flow

#### Adding a New Achievement

1. Define achievement in `FitnessMilestoneController.initializeDefaultAchievements()`:
```kotlin
achievements.add(
    FitnessMilestone(
        id = nextId++,
        title = "Achievement Title",
        description = "Achievement Description",
        requiredSteps = 50000,
        iconResId = R.drawable.ic_achievement,
        level = 5
    )
)
```

2. Update achievement unlock logic in `FitnessMilestoneController.unlockAchievementIfEligible()`

3. Test with `FitnessMilestoneControllerTest`

#### Adding a New Database Entity

1. **Create Entity Class:**
```kotlin
@Entity(tableName = "new_table")
data class NewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val field1: String,
    val field2: Int
)
```

2. **Create DAO:**
```kotlin
@Dao
interface NewEntityDao {
    @Query("SELECT * FROM new_table")
    suspend fun getAll(): List<NewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: NewEntity)
}
```

3. **Create Database:**
```kotlin
@Database(entities = [NewEntity::class], version = 1)
abstract class NewEntityDatabase : RoomDatabase() {
    abstract fun dao(): NewEntityDao

    companion object {
        @Volatile
        private var INSTANCE: NewEntityDatabase? = null

        fun getDatabase(context: Context): NewEntityDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NewEntityDatabase::class.java,
                    "new_entity_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

4. **Create Repository:**
```kotlin
interface INewEntityRepository {
    suspend fun getAll(): List<NewEntity>
    suspend fun insert(entity: NewEntity)
}

class NewEntityRepository(
    private val dao: NewEntityDao
) : INewEntityRepository {
    override suspend fun getAll() = withContext(Dispatchers.IO) {
        dao.getAll()
    }
}
```

5. **Export Schema:** Schema will be exported to `app/schemas/`

6. **Write Tests:** Create DAO test in `androidTest`

### Git Workflow

**Current Branch:** `claude/claude-md-mi2xzea4cv3t8ntd-016MMRvjR3qkhXZgL3mj9Rhv`

**Commit Message Style:**
Based on recent commits, use clear, descriptive messages:
```
Refactor: KDoc
Refactor: restructure entire package structure
Refactor: test not implemented methods
Add: Feature description
Fix: Bug description
```

**Committing Changes:**
```bash
# Stage changes
git add .

# Commit with descriptive message
git commit -m "Add: New achievement system feature"

# Push to feature branch
git push -u origin claude/claude-md-mi2xzea4cv3t8ntd-016MMRvjR3qkhXZgL3mj9Rhv
```

## Important Patterns & Gotchas

### 1. Sensor Lifecycle Management

**Pattern:**
```kotlin
override fun startTracking() {
    if (stepSensor != null && !isActive) {
        sensorManager.registerListener(
            this,
            stepSensor,
            SensorManager.SENSOR_DELAY_NORMAL
        )
        isActive = true
    }
}

override fun stopTracking() {
    if (isActive) {
        sensorManager.unregisterListener(this)
        isActive = false
    }
}
```

**Gotcha:** Always unregister sensors to prevent battery drain and memory leaks.

### 2. LiveData Observer Cleanup

**Pattern:**
```kotlin
private val observer = Observer<Int> { value ->
    // Handle value
}

fun startObserving() {
    liveData.observeForever(observer)
}

fun stopObserving() {
    liveData.removeObserver(observer)
}
```

**Gotcha:** `observeForever` requires manual cleanup. Prefer lifecycle-aware observers in fragments.

### 3. Room Database Migrations

**Current Strategy:** Destructive migration
```kotlin
Room.databaseBuilder(...)
    .fallbackToDestructiveMigration()
    .build()
```

**Gotcha:** This deletes all data on schema changes. For production, implement proper migrations.

### 4. Singleton Database Pattern

**Pattern:**
```kotlin
companion object {
    @Volatile
    private var INSTANCE: Database? = null

    fun getDatabase(context: Context): Database {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(...)
            INSTANCE = instance
            instance
        }
    }
}
```

**Gotcha:** Double-checked locking prevents race conditions in multi-threaded environments.

### 5. ViewModel Scope for Coroutines

**Pattern:**
```kotlin
fun loadData() {
    viewModelScope.launch {
        val data = repository.getData()
        _liveData.postValue(data)
    }
}
```

**Gotcha:** Use `viewModelScope` for automatic cancellation when ViewModel is cleared.

### 6. SharedPreferences Access

**Pattern:**
```kotlin
private val prefs = context.getSharedPreferences("name", Context.MODE_PRIVATE)

fun saveValue(key: String, value: Int) {
    prefs.edit().putInt(key, value).apply()
}

fun getValue(key: String, default: Int): Int {
    return prefs.getInt(key, default)
}
```

**Gotcha:** Use `apply()` instead of `commit()` for async writes unless you need the return value.

### 7. Date Handling for Daily Reset

**Pattern:**
```kotlin
private fun isNewDay(): Boolean {
    val currentDate = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val lastSavedDate = preferences.getInt("last_date", -1)
    return currentDate != lastSavedDate
}

private fun resetDailySteps() {
    dailySteps = 0
    val currentDate = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    preferences.edit().putInt("last_date", currentDate).apply()
}
```

**Gotcha:** Use `Calendar.DAY_OF_YEAR` for daily reset logic to handle year boundaries correctly.

### 8. Permission Handling

**Required Permissions:**
- `android.permission.ACTIVITY_RECOGNITION` (Android Q+)
- `android.permission.FOREGROUND_SERVICE`
- `android.permission.BODY_SENSORS`
- `android.permission.POST_NOTIFICATIONS` (Android 13+)

**Pattern:**
```kotlin
if (ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACTIVITY_RECOGNITION
    ) != PackageManager.PERMISSION_GRANTED
) {
    ActivityCompat.requestPermissions(
        activity,
        arrayOf(Manifest.permission.ACTIVITY_RECOGNITION),
        REQUEST_CODE
    )
}
```

### 9. Notification Channels (Android O+)

**Pattern:**
```kotlin
private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Channel Name",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager.createNotificationChannel(channel)
    }
}
```

### 10. ViewBinding Usage

**Pattern:**
```kotlin
private var _binding: FragmentHomeBinding? = null
private val binding get() = _binding!!

override fun onCreateView(...): View {
    _binding = FragmentHomeBinding.inflate(inflater, container, false)
    return binding.root
}

override fun onDestroyView() {
    super.onDestroyView()
    _binding = null
}
```

**Gotcha:** Always null out binding in `onDestroyView()` to prevent memory leaks.

## AI Assistant Guidelines

### When Adding Features

1. **Always create interfaces first** for testability
2. **Follow the 4-layer architecture** (UI → Controller → Service → Data)
3. **Use suspend functions** for any I/O or long-running operations
4. **Write KDoc in German** with @param and @return tags
5. **Create tests** for all new functionality
6. **Use LiveData** for reactive data in ViewModels
7. **Follow naming conventions** (I-prefix for interfaces, descriptive names)
8. **Log important events** with appropriate TAG
9. **Handle errors gracefully** with try-catch and user-friendly messages
10. **Update this CLAUDE.md** if you add significant new patterns

### When Refactoring

1. **Maintain interface contracts** to avoid breaking changes
2. **Run all tests** before and after refactoring
3. **Update documentation** to reflect changes
4. **Preserve the layered architecture**
5. **Don't mix UI and business logic**
6. **Keep ViewModels free of Android framework dependencies** (except LiveData/ViewModel)

### When Fixing Bugs

1. **Write a failing test first** (TDD approach)
2. **Identify the layer** where the bug exists
3. **Fix at the appropriate layer** (don't bypass architecture)
4. **Verify the fix** with the test
5. **Check for similar bugs** in related code
6. **Add logging** if the bug was hard to diagnose

### When Writing Tests

1. **Use MockK** for Kotlin code (preferred over Mockito)
2. **Use InstantTaskExecutorRule** for LiveData tests
3. **Use runTest** for coroutine tests
4. **Use in-memory databases** for DAO tests
5. **Test the interface contract**, not the implementation
6. **Write descriptive test names** in Given-When-Then format
7. **Follow the 3-A pattern** (Arrange, Act, Assert)

### Common Pitfalls to Avoid

1. **Don't bypass the repository layer** to access DAOs directly from ViewModels
2. **Don't use GlobalScope** for coroutines (use viewModelScope or lifecycleScope)
3. **Don't forget to unregister sensors/observers**
4. **Don't block the main thread** with I/O operations
5. **Don't hardcode strings** (use string resources)
6. **Don't use lateinit** for nullable types (use nullable types instead)
7. **Don't mix business logic with UI logic**
8. **Don't forget to handle null cases** (leverage Kotlin's null safety)
9. **Don't use !! operator** unless you're 100% certain it's not null
10. **Don't write English documentation** (use German KDoc)

## Useful Commands

### Build & Run
```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Install on device
./gradlew installDebug

# Build and install
./gradlew clean assembleDebug installDebug
```

### Testing
```bash
# Run all tests
./gradlew test connectedAndroidTest

# Run specific test class
./gradlew test --tests "*.DailyActivityControllerTest"

# Run with info logging
./gradlew test --info
```

### Database
```bash
# Export Room schema
./gradlew kaptDebugKotlin

# View schemas
ls -la app/schemas/
```

### Dependencies
```bash
# List dependencies
./gradlew dependencies

# Update dependency versions (check libs.versions.toml)
```

## Resources

### Key Files to Reference

- **Architecture:** `MainActivity.kt`, `HomeViewModel.kt`
- **Database Patterns:** `data/dailyActivity/DailyActivityDatabase.kt`
- **Repository Pattern:** `repository/DailyActivityRepository.kt`
- **Controller Pattern:** `controller/DailyActivityController.kt`
- **Testing Examples:** `androidTest/kotlin/.../e2e/StepForwardEndToEndTest.kt`
- **Service Pattern:** `service/ActivityTrackingManager.kt`

### External Documentation

- [Android Jetpack](https://developer.android.com/jetpack)
- [Room Database](https://developer.android.com/training/data-storage/room)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [MockK Documentation](https://mockk.io/)
- [Retrofit Documentation](https://square.github.io/retrofit/)

---

**Last Updated:** 2025-11-17
**Version:** 1.0
**Codebase State:** Based on commit `6335f34 Refactor: KDoc`
