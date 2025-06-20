package com.example.stepforward_snapshot_10.service

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class StepManagerTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @MockK
    private lateinit var context: Context

    @MockK
    private lateinit var stepDatabase: StepDatabase

    @MockK
    private lateinit var stepDao: StepDao

    private lateinit var stepManager: StepManager
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        Dispatchers.setMain(testDispatcher)

        // Mock database
        every { StepDatabase.getDatabase(context) } returns stepDatabase
        every { stepDatabase.stepDao() } returns stepDao

        stepManager = StepManager(context)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `saveSteps saves correct data to database`() = runTest {
        // Given
        val steps = 1000
        val timestamp = System.currentTimeMillis()
        every { stepDao.insertStepData(any()) } returns 1L

        // When
        stepManager.saveSteps(steps, timestamp)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify {
            stepDao.insertStepData(match { stepData ->
                stepData.steps == steps &&
                        stepData.timestamp == timestamp &&
                        stepData.calories == 40f && // 1000 * 0.04
                        stepData.distance == 0.75f // 1000 * 0.75 / 1000
            })
        }
    }

    @Test
    fun `saveSteps does nothing for zero or negative steps`() = runTest {
        // When
        stepManager.saveSteps(0)
        stepManager.saveSteps(-100)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(exactly = 0) { stepDao.insertStepData(any()) }
    }

    @Test
    fun `getTodayStepData returns correct LiveData`() {
        // Given
        val expectedLiveData = MutableLiveData<List<StepData>>()
        every { stepDao.getStepDataForDay(any(), any()) } returns expectedLiveData

        // When
        val result = stepManager.getTodayStepData()

        // Then
        Assert.assertEquals(expectedLiveData, result)
        verify { stepDao.getStepDataForDay(any(), any()) }
    }

    @Test
    fun `getTotalStepsForPeriod returns correct value`() = runTest {
        // Given
        val startTime = 1000L
        val endTime = 2000L
        val expectedSteps = 5000
        every { stepDao.getTotalStepsForPeriod(startTime, endTime) } returns expectedSteps

        // When
        val result = stepManager.getTotalStepsForPeriod(startTime, endTime)

        // Then
        Assert.assertEquals(expectedSteps, result)
        verify { stepDao.getTotalStepsForPeriod(startTime, endTime) }
    }

    @Test
    fun `getTotalStepsForPeriod returns zero when null from DAO`() = runTest {
        // Given
        val startTime = 1000L
        val endTime = 2000L
        every { stepDao.getTotalStepsForPeriod(startTime, endTime) } returns null

        // When
        val result = stepManager.getTotalStepsForPeriod(startTime, endTime)

        // Then
        Assert.assertEquals(0, result)
    }

    @Test
    fun `getTotalDistanceForPeriod returns correct value`() = runTest {
        // Given
        val startTime = 1000L
        val endTime = 2000L
        val expectedDistance = 5.5f
        every { stepDao.getTotalDistanceForPeriod(startTime, endTime) } returns expectedDistance

        // When
        val result = stepManager.getTotalDistanceForPeriod(startTime, endTime)

        // Then
        Assert.assertEquals(expectedDistance, result, 0.01f)
        verify { stepDao.getTotalDistanceForPeriod(startTime, endTime) }
    }

    @Test
    fun `getTotalCaloriesForPeriod returns correct value`() = runTest {
        // Given
        val startTime = 1000L
        val endTime = 2000L
        val expectedCalories = 200f
        every { stepDao.getTotalCaloriesForPeriod(startTime, endTime) } returns expectedCalories

        // When
        val result = stepManager.getTotalCaloriesForPeriod(startTime, endTime)

        // Then
        Assert.assertEquals(expectedCalories, result, 0.01f)
        verify { stepDao.getTotalCaloriesForPeriod(startTime, endTime) }
    }
}
