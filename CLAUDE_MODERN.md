# CLAUDE.md - StepForward Fitness Tracking (Moderne Architektur)

## Project Overview

**StepForward** ist eine native Android Fitness-Tracking-App basierend auf **moderner Clean Architecture**, **Jetpack Compose UI**, **Hilt Dependency Injection** und **Kotlin Flow**. Die App folgt den neuesten Android-Entwicklungsstandards und Best Practices.

**Key Metrics:**
- **Sprache:** Kotlin (100%)
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 34 (Android 14)
- **Architektur:** Clean Architecture (Domain, Data, Presentation)
- **UI:** Jetpack Compose + Material Design 3
- **DI:** Hilt
- **Async:** Kotlin Coroutines + Flow

## Moderne Clean Architecture

### Architekturübersicht

```
┌─────────────────────────────────────────────────────────────┐
│  PRESENTATION LAYER (UI + ViewModels)                       │
│  - Jetpack Compose Screens                                  │
│  - ViewModels mit StateFlow                                 │
│  - UI States (immutable data classes)                       │
│  - Hilt Injection (@HiltViewModel)                          │
└────────────┬───────────────────────────────────────────────┘
             │ Use Cases
┌────────────▼───────────────────────────────────────────────┐
│  DOMAIN LAYER (Business Logic)                              │
│  - Use Cases (einzelne Business-Operationen)                │
│  - Domain Models (reine Kotlin-Klassen)                     │
│  - Repository Interfaces                                    │
└────────────┬───────────────────────────────────────────────┘
             │ Repository Implementations
┌────────────▼───────────────────────────────────────────────┐
│  DATA LAYER (Daten-Quellen)                                 │
│  - Repository Implementations                               │
│  - Room Database (konsolidiert)                             │
│  - Retrofit API Service                                     │
│  - Mapper (Entity ↔ Domain Model)                           │
│  - DAOs mit Flow                                            │
└─────────────────────────────────────────────────────────────┘
```

### Package-Struktur (Clean Architecture)

```
com.tracking.stepforward/
│
├── presentation/                    # PRESENTATION LAYER
│   ├── home/
│   │   ├── HomeScreen.kt           # Compose UI
│   │   ├── HomeViewModel.kt        # ViewModel mit StateFlow
│   │   └── HomeUiState.kt          # UI State
│   ├── history/
│   ├── settings/
│   ├── theme/                      # Material Design 3
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── common/                     # Gemeinsame UI-Komponenten
│
├── domain/                         # DOMAIN LAYER
│   ├── model/                      # Domain Models
│   │   ├── DailyActivity.kt
│   │   ├── Achievement.kt
│   │   └── UserProfile.kt
│   ├── repository/                 # Repository Interfaces
│   │   ├── ActivityRepository.kt
│   │   ├── AchievementRepository.kt
│   │   └── UserProfileRepository.kt
│   └── usecase/                    # Use Cases
│       ├── GetTodayStepsUseCase.kt
│       ├── SaveActivityUseCase.kt
│       ├── CheckAndUnlockAchievementsUseCase.kt
│       └── ...
│
├── data/                           # DATA LAYER
│   ├── local/                      # Room Database
│   │   ├── StepForwardDatabase.kt  # Konsolidierte DB
│   │   ├── entity/                 # Room Entities
│   │   │   ├── DailyActivityEntity.kt
│   │   │   ├── AchievementEntity.kt
│   │   │   └── UserProfileEntity.kt
│   │   └── dao/                    # DAOs mit Flow
│   │       ├── DailyActivityDao.kt
│   │       ├── AchievementDao.kt
│   │       └── UserProfileDao.kt
│   ├── remote/                     # Retrofit API
│   │   ├── api/
│   │   │   └── StepApiService.kt
│   │   └── dto/
│   │       └── StepUploadDto.kt
│   └── repository/                 # Repository Implementations
│       ├── ActivityRepositoryImpl.kt
│       ├── AchievementRepositoryImpl.kt
│       ├── UserProfileRepositoryImpl.kt
│       └── mapper/                 # Entity ↔ Domain Mapper
│           ├── DailyActivityMapper.kt
│           ├── AchievementMapper.kt
│           └── UserProfileMapper.kt
│
├── di/                             # DEPENDENCY INJECTION (Hilt)
│   ├── DatabaseModule.kt
│   ├── NetworkModule.kt
│   └── RepositoryModule.kt
│
├── core/                           # Core Utilities
│   └── util/
│
└── StepForwardApplication.kt       # Application Class (@HiltAndroidApp)
```

## Technologie-Stack (Modern)

### Core Frameworks

**UI Layer:**
- **Jetpack Compose:** Deklarative UI (kein XML)
- **Material Design 3:** Moderne UI-Components
- **Compose Navigation:** Type-safe Navigation
- **Compose ViewModel:** Integration mit Lifecycle

**Architecture Components:**
- **Hilt:** Dependency Injection (Google-empfohlen)
- **ViewModel:** Lifecycle-aware Datenhaltung
- **StateFlow:** Reaktive State-Verwaltung
- **Kotlin Flow:** Asynchrone Datenströme

**Data Layer:**
- **Room 2.7.1:** SQLite-Abstraktion mit Flow
- **Retrofit 2.9.0:** REST API-Client
- **OkHttp 4.12.0:** HTTP-Client
- **Gson 2.10.1:** JSON-Serialisierung

**Asynchrone Programmierung:**
- **Kotlin Coroutines 1.9.0:** Strukturierte Concurrency
- **Flow:** Reaktive Streams
- **viewModelScope:** Lifecycle-aware Coroutines

### Dependency Versions

```toml
[versions]
compose-bom = "2024.12.01"
hilt = "2.52"
room = "2.7.1"
retrofit = "2.9.0"
coroutines = "1.9.0"
```

## Clean Architecture Patterns

### 1. Domain Layer (Business Logic)

**Domain Models** - Reine Kotlin-Klassen ohne Android-Dependencies:

```kotlin
package com.tracking.stepforward.domain.model

data class DailyActivity(
    val id: Long = 0,
    val timestamp: Long,
    val steps: Int,
    val calories: Float,
    val distance: Float
)
```

**Repository Interfaces** - Contracts ohne Implementation:

```kotlin
package com.tracking.stepforward.domain.repository

interface ActivityRepository {
    suspend fun saveActivity(activity: DailyActivity): Long
    fun getAllActivities(): Flow<List<DailyActivity>>
    suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int
}
```

**Use Cases** - Einzelne Business-Operationen:

```kotlin
package com.tracking.stepforward.domain.usecase

class GetTodayStepsUseCase @Inject constructor(
    private val activityRepository: ActivityRepository
) {
    suspend operator fun invoke(): Int {
        val (startOfDay, endOfDay) = getTodayTimeRange()
        return activityRepository.getTotalStepsForPeriod(startOfDay, endOfDay)
    }
}
```

### 2. Data Layer (Implementierung)

**Room Entities** - Datenbank-Repräsentation:

```kotlin
@Entity(tableName = "daily_activities")
data class DailyActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val steps: Int,
    val calories: Float,
    val distance: Float
)
```

**DAOs mit Flow** - Reaktive Datenbankabfragen:

```kotlin
@Dao
interface DailyActivityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: DailyActivityEntity): Long

    @Query("SELECT * FROM daily_activities ORDER BY timestamp DESC")
    fun getAllActivities(): Flow<List<DailyActivityEntity>>
}
```

**Mapper** - Trennung von Entity und Domain Model:

```kotlin
fun DailyActivityEntity.toDomainModel(): DailyActivity {
    return DailyActivity(
        id = id,
        timestamp = timestamp,
        steps = steps,
        calories = calories,
        distance = distance
    )
}
```

**Repository Implementation** mit Hilt-Injection:

```kotlin
@Singleton
class ActivityRepositoryImpl @Inject constructor(
    private val dailyActivityDao: DailyActivityDao,
    private val apiService: StepApiService
) : ActivityRepository {

    override suspend fun saveActivity(activity: DailyActivity): Long {
        return dailyActivityDao.insertActivity(activity.toEntity())
    }

    override fun getAllActivities(): Flow<List<DailyActivity>> {
        return dailyActivityDao.getAllActivities()
            .map { entities -> entities.toDomainModelList() }
    }
}
```

### 3. Presentation Layer (UI + ViewModel)

**UI State** - Immutable State-Objekte:

```kotlin
data class HomeUiState(
    val steps: Int = 0,
    val calories: Float = 0f,
    val distance: Float = 0f,
    val dailyGoal: Int = 10000,
    val progress: Float = 0f,
    val isLoading: Boolean = false,
    val uploadStatus: UploadStatus = UploadStatus.Idle
)

sealed class UploadStatus {
    data object Idle : UploadStatus()
    data object Uploading : UploadStatus()
    data class Success(val message: String) : UploadStatus()
    data class Error(val message: String) : UploadStatus()
}
```

**ViewModel mit Hilt**:

```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTodayStepsUseCase: GetTodayStepsUseCase,
    private val saveActivityUseCase: SaveActivityUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun updateSteps(steps: Int) {
        viewModelScope.launch {
            saveActivityUseCase(steps)
            _uiState.update { it.copy(steps = steps) }
        }
    }
}
```

**Compose Screen**:

```kotlin
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column {
        Text(
            text = "${uiState.steps}",
            style = MaterialTheme.typography.displayLarge
        )
        // Weitere UI-Komponenten
    }
}
```

## Hilt Dependency Injection

### Module Setup

**DatabaseModule:**

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideStepForwardDatabase(
        @ApplicationContext context: Context
    ): StepForwardDatabase {
        return Room.databaseBuilder(
            context,
            StepForwardDatabase::class.java,
            "stepforward_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideDailyActivityDao(db: StepForwardDatabase) = db.dailyActivityDao()
}
```

**RepositoryModule:**

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindActivityRepository(
        impl: ActivityRepositoryImpl
    ): ActivityRepository
}
```

**NetworkModule:**

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.example.com")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
```

### Application Class

```kotlin
@HiltAndroidApp
class StepForwardApplication : Application()
```

In `AndroidManifest.xml`:

```xml
<application
    android:name=".StepForwardApplication"
    ...>
</application>
```

## Konsolidierte Datenbank

### Alte Struktur (3 separate Datenbanken)
❌ DailyActivityDatabase
❌ FitnessMilestoneDatabase
❌ UserFitnessProfileDatabase

### Neue Struktur (1 konsolidierte Datenbank)
✅ **StepForwardDatabase** mit 3 Tabellen:
- `daily_activities`
- `achievements`
- `user_profile`

**Vorteile:**
- Bessere Performance (eine DB-Connection)
- Transaktionen über Tabellen hinweg möglich
- Einfachere Verwaltung
- Single source of truth

```kotlin
@Database(
    entities = [
        DailyActivityEntity::class,
        AchievementEntity::class,
        UserProfileEntity::class
    ],
    version = 1
)
abstract class StepForwardDatabase : RoomDatabase() {
    abstract fun dailyActivityDao(): DailyActivityDao
    abstract fun achievementDao(): AchievementDao
    abstract fun userProfileDao(): UserProfileDao
}
```

## Jetpack Compose Best Practices

### State Management

**Unidirectional Data Flow:**

```
User Action → ViewModel → Update State → Recompose UI
    ↑                                         │
    └─────────────────────────────────────────┘
```

### Komponentenhierarchie

```kotlin
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    // State collection
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Content composable
    HomeContent(
        uiState = uiState,
        onEvent = viewModel::handleEvent
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onEvent: (HomeEvent) -> Unit
) {
    // Stateless UI
}
```

### Material Design 3 Theme

```kotlin
@Composable
fun StepForwardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
```

## Code-Konventionen (Modern)

### Naming

**Use Cases:** Verb + Noun + UseCase
- `GetTodayStepsUseCase`
- `SaveActivityUseCase`
- `CheckAndUnlockAchievementsUseCase`

**ViewModels:** Feature + ViewModel
- `HomeViewModel`
- `HistoryViewModel`
- `SettingsViewModel`

**UI States:** Feature + UiState
- `HomeUiState`
- `HistoryUiState`

**Repositories:** Domain + Repository
- `ActivityRepository` (Interface)
- `ActivityRepositoryImpl` (Implementation)

### KDoc-Stil (Deutsch)

```kotlin
/**
 * Use Case zum Abrufen der heutigen Gesamtschritte.
 * Kapselt die Business-Logik für die Berechnung des heutigen Zeitraums.
 *
 * @param activityRepository Repository für Aktivitätsdaten
 */
class GetTodayStepsUseCase @Inject constructor(
    private val activityRepository: ActivityRepository
) {
    /**
     * Führt den Use Case aus und gibt die heutigen Gesamtschritte zurück.
     *
     * @return Anzahl der heutigen Schritte
     */
    suspend operator fun invoke(): Int
}
```

### Kotlin Best Practices

**1. StateFlow statt LiveData:**

```kotlin
// ❌ Alt (LiveData)
private val _steps = MutableLiveData<Int>()
val steps: LiveData<Int> = _steps

// ✅ Neu (StateFlow)
private val _steps = MutableStateFlow(0)
val steps: StateFlow<Int> = _steps.asStateFlow()
```

**2. Flow statt Callbacks:**

```kotlin
// ❌ Alt
fun getActivities(callback: (List<Activity>) -> Unit)

// ✅ Neu
fun getActivities(): Flow<List<Activity>>
```

**3. Use Cases statt direkte Repository-Calls:**

```kotlin
// ❌ Alt (im ViewModel)
val steps = repository.getTotalStepsForPeriod(start, end)

// ✅ Neu (Use Case)
val steps = getTodayStepsUseCase()
```

**4. Sealed Classes für States:**

```kotlin
sealed class UploadStatus {
    data object Idle : UploadStatus()
    data object Loading : UploadStatus()
    data class Success(val message: String) : UploadStatus()
    data class Error(val error: String) : UploadStatus()
}
```

**5. Extension Functions für Mapper:**

```kotlin
fun DailyActivityEntity.toDomainModel() = DailyActivity(...)
fun DailyActivity.toEntity() = DailyActivityEntity(...)
```

## Entwicklungs-Workflows

### Neue Feature hinzufügen

**1. Domain Layer (Business Logic):**

```kotlin
// Domain Model
data class NewFeature(val id: Long, val data: String)

// Repository Interface
interface NewFeatureRepository {
    fun getFeatures(): Flow<List<NewFeature>>
}

// Use Case
class GetFeaturesUseCase @Inject constructor(
    private val repository: NewFeatureRepository
) {
    operator fun invoke() = repository.getFeatures()
}
```

**2. Data Layer:**

```kotlin
// Entity
@Entity(tableName = "new_features")
data class NewFeatureEntity(...)

// DAO
@Dao
interface NewFeatureDao {
    @Query("SELECT * FROM new_features")
    fun getAll(): Flow<List<NewFeatureEntity>>
}

// Repository Implementation
@Singleton
class NewFeatureRepositoryImpl @Inject constructor(
    private val dao: NewFeatureDao
) : NewFeatureRepository {
    override fun getFeatures() = dao.getAll().map { it.toDomainModelList() }
}
```

**3. DI Module:**

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class NewFeatureModule {
    @Binds
    abstract fun bindRepository(impl: NewFeatureRepositoryImpl): NewFeatureRepository
}
```

**4. Presentation Layer:**

```kotlin
// UI State
data class FeatureUiState(
    val features: List<NewFeature> = emptyList(),
    val isLoading: Boolean = false
)

// ViewModel
@HiltViewModel
class FeatureViewModel @Inject constructor(
    private val getFeaturesUseCase: GetFeaturesUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(FeatureUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadFeatures()
    }

    private fun loadFeatures() {
        viewModelScope.launch {
            getFeaturesUseCase().collect { features ->
                _uiState.update { it.copy(features = features) }
            }
        }
    }
}

// Compose Screen
@Composable
fun FeatureScreen(viewModel: FeatureViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn {
        items(uiState.features) { feature ->
            FeatureItem(feature)
        }
    }
}
```

## Testing (Modern)

### Unit Tests

**Use Case Tests:**

```kotlin
class GetTodayStepsUseCaseTest {
    private lateinit var useCase: GetTodayStepsUseCase
    private val repository = mockk<ActivityRepository>()

    @Test
    fun `invoke returns today steps`() = runTest {
        coEvery { repository.getTotalStepsForPeriod(any(), any()) } returns 5000

        val result = useCase()

        assertEquals(5000, result)
    }
}
```

**ViewModel Tests:**

```kotlin
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: HomeViewModel
    private val getTodayStepsUseCase = mockk<GetTodayStepsUseCase>()

    @Test
    fun `uiState updates when steps are loaded`() = runTest {
        coEvery { getTodayStepsUseCase() } returns 3000

        viewModel = HomeViewModel(getTodayStepsUseCase)

        advanceUntilIdle()
        assertEquals(3000, viewModel.uiState.value.steps)
    }
}
```

### Compose UI Tests:**

```kotlin
@HiltAndroidTest
class HomeScreenTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreen_displaysSteps() {
        composeRule.setContent {
            StepForwardTheme {
                HomeScreen()
            }
        }

        composeRule
            .onNodeWithText("Schritte")
            .assertIsDisplayed()
    }
}
```

## Migration von Alt zu Neu

### LiveData → StateFlow

```kotlin
// Alt
private val _data = MutableLiveData<String>()
val data: LiveData<String> = _data

_data.value = "new value"
_data.postValue("from background")

// Neu
private val _data = MutableStateFlow("")
val data: StateFlow<String> = _data.asStateFlow()

_data.value = "new value"  // Thread-safe
_data.update { "new value" }  // Empfohlen
```

### ViewModelFactory → Hilt

```kotlin
// Alt
class MyViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MyViewModel(repository) as T
    }
}

// Im Fragment
val viewModel by viewModels<MyViewModel> { factory }

// Neu
@HiltViewModel
class MyViewModel @Inject constructor(
    private val repository: MyRepository
) : ViewModel()

// Im Fragment/Composable
@Composable
fun MyScreen(viewModel: MyViewModel = hiltViewModel())
```

### Manual DI → Hilt Modules

```kotlin
// Alt (im ViewModel/Fragment)
val db = MyDatabase.getInstance(context)
val dao = db.myDao()
val repository = MyRepositoryImpl(dao)

// Neu (Hilt Module)
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context) =
        MyDatabase.getInstance(context)

    @Provides
    fun provideDao(db: MyDatabase) = db.myDao()
}

// Im ViewModel
@HiltViewModel
class MyViewModel @Inject constructor(
    private val repository: MyRepository  // Automatisch injiziert
) : ViewModel()
```

## AI Assistant Guidelines

### Bei neuen Features

1. **Domain-First:** Starte mit Domain Models und Use Cases
2. **Interface-Based:** Erstelle Interfaces vor Implementierungen
3. **Hilt Injection:** Nutze Constructor Injection für alle Dependencies
4. **StateFlow:** Verwende StateFlow statt LiveData
5. **Immutable States:** UI States sind immutable data classes
6. **Use Cases:** Kapsle Business Logic in Use Cases
7. **Compose:** Erstelle neue UI mit Compose, nicht XML
8. **German KDoc:** Dokumentiere auf Deutsch

### Bei Refactoring

1. **Schrittweise Migration:** Nicht alles auf einmal ändern
2. **Parallel Support:** Alte und neue Implementierung können koexistieren
3. **Tests zuerst:** Stelle sicher, dass Tests existieren
4. **Backwards Compatibility:** Behalte alte APIs während der Migration

### Häufige Fehler vermeiden

1. ❌ **Nicht:** Android-Framework in Domain Layer
   ✅ **Stattdessen:** Reine Kotlin-Klassen

2. ❌ **Nicht:** ViewModels direkt Repositories injizieren
   ✅ **Stattdessen:** Use Cases injizieren

3. ❌ **Nicht:** State direkt mutieren
   ✅ **Stattdessen:** `.update { }` oder `.value = ` nutzen

4. ❌ **Nicht:** `GlobalScope.launch`
   ✅ **Stattdessen:** `viewModelScope.launch`

5. ❌ **Nicht:** Blocking Calls im Main Thread
   ✅ **Stattdessen:** `suspend fun` + Coroutines

6. ❌ **Nicht:** LiveData in neuen Features
   ✅ **Stattdessen:** StateFlow/Flow

7. ❌ **Nicht:** XML Layouts für neue Screens
   ✅ **Stattdessen:** Jetpack Compose

8. ❌ **Nicht:** Manual Dependency Creation
   ✅ **Stattdessen:** Hilt Injection

## Nützliche Commands

### Build

```bash
# Gradle sync mit neuen Dependencies
./gradlew clean build

# Nur Compose kompilieren
./gradlew compileDebugKotlin

# App installieren
./gradlew installDebug
```

### Hilt

```bash
# Hilt-generierte Dateien ansehen
./gradlew :app:kaptDebugKotlin --info
```

### Testing

```bash
# Unit Tests
./gradlew test

# Instrumented Tests
./gradlew connectedAndroidTest

# Compose Tests
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=*.HomeScreenTest
```

## Wichtige Dateien

**Build Configuration:**
- `gradle/libs.versions.toml` - Version Catalog (Compose, Hilt, etc.)
- `app/build.gradle.kts` - App-Module Konfiguration

**Dependency Injection:**
- `di/DatabaseModule.kt` - Datenbank-Provider
- `di/NetworkModule.kt` - Retrofit/OkHttp-Provider
- `di/RepositoryModule.kt` - Repository-Bindings

**Database:**
- `data/local/StepForwardDatabase.kt` - Konsolidierte DB

**Presentation:**
- `presentation/home/HomeScreen.kt` - Compose UI
- `presentation/home/HomeViewModel.kt` - ViewModel mit StateFlow
- `presentation/theme/Theme.kt` - Material 3 Theme

---

**Letzte Aktualisierung:** 2025-11-17
**Version:** 2.0 (Moderne Clean Architecture)
**Migration:** Von Legacy-Architektur zu Clean Architecture + Compose
