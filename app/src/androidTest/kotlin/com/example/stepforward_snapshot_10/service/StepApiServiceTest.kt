package com.example.stepforward_snapshot_10.service

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class StepApiServiceTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var stepApiService: StepApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        stepApiService = retrofit.create(StepApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `uploadSteps sends correct request and receives response`() = runTest {
        // Given
        val expectedResponse = StepUploadResponse("success", "Steps uploaded successfully")
        val mockResponse = MockResponse()
            .setResponseCode(200)
            .setBody(Gson().toJson(expectedResponse))
        mockWebServer.enqueue(mockResponse)

        val stepRequest = StepUploadRequest("TestUser", 5000)

        // When
        val response = stepApiService.uploadSteps(stepRequest)

        // Then
        Assert.assertTrue(response.isSuccessful)
        Assert.assertEquals(expectedResponse.status, response.body()?.status)
        Assert.assertEquals(expectedResponse.message, response.body()?.message)

        // Verify request
        val recordedRequest = mockWebServer.takeRequest()
        Assert.assertEquals("POST", recordedRequest.method)
        Assert.assertEquals("/upload", recordedRequest.path)

        val requestBody = Gson().fromJson(recordedRequest.body.readUtf8(), StepUploadRequest::class.java)
        Assert.assertEquals("TestUser", requestBody.name)
        Assert.assertEquals(5000, requestBody.steps)
    }

    @Test
    fun `uploadSteps handles error response correctly`() = runTest {
        // Given
        val mockResponse = MockResponse()
            .setResponseCode(400)
            .setBody("{\"error\": \"Invalid request\"}")
        mockWebServer.enqueue(mockResponse)

        val stepRequest = StepUploadRequest("TestUser", -1)

        // When
        val response = stepApiService.uploadSteps(stepRequest)

        // Then
        Assert.assertFalse(response.isSuccessful)
        Assert.assertEquals(400, response.code())
    }
}

// Mock Helper Classes
class MockSharedPreferences : SharedPreferences {
    private val data = mutableMapOf<String, Any?>()
    private val editor = MockEditor()

    override fun getAll(): MutableMap<String, *> = data.toMutableMap()
    override fun getString(key: String?, defValue: String?): String? = data[key] as? String ?: defValue
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = data[key] as? MutableSet<String> ?: defValues
    override fun getInt(key: String?, defValue: Int): Int = data[key] as? Int ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = data[key] as? Long ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = data[key] as? Float ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = data[key] as? Boolean ?: defValue
    override fun contains(key: String?): Boolean = data.containsKey(key)
    override fun edit(): SharedPreferences.Editor = editor
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    inner class MockEditor : SharedPreferences.Editor {
        private val changes = mutableMapOf<String, Any?>()

        override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply { changes[key!!] = value }
        override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = apply { changes[key!!] = values }
        override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply { changes[key!!] = value }
        override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply { changes[key!!] = value }
        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply { changes[key!!] = value }
        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply { changes[key!!] = value }
        override fun remove(key: String?): SharedPreferences.Editor = apply { changes[key!!] = null }
        override fun clear(): SharedPreferences.Editor = apply { changes.clear(); data.clear() }
        override fun commit(): Boolean { apply(); return true }
        override fun apply() { data.putAll(changes); changes.clear() }
    }
}