/*
 * This file manages the interaction between the application and the Android Health Connect system, including permissions and data synchronisation.
 */

package com.example.movesmart.health

import android.content.Context
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.*
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.movesmart.database.HealthDataRepository
import com.example.movesmart.database.SleepRecordEntity
import com.example.movesmart.database.HrvRecordEntity
import com.example.movesmart.database.ActivityRecordEntity
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.UUID

/**
 * This code performs the management of Health Connect integration, handling data requests and permission checks.
 */
class HealthConnectManager(private val context: Context) {

    // This code initialises the Health Connect client instance if it is available on the device
    private val healthConnectClient by lazy {
        HealthConnectClient.getOrCreate(context)
    }

    /**
     * This code defines the set of specific read permissions that the application requires to function.
     */
    val permissions = setOf(
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(HeartRateVariabilityRmssdRecord::class),
        HealthPermission.getReadPermission(RestingHeartRateRecord::class),
    )

    /**
     * This code performs a check to see if the user has granted all the necessary health data permissions.
     */
    suspend fun hasAllPermissions(): Boolean {
        // This code retrieves the current list of granted permissions from the system
        val granted = healthConnectClient.permissionController
            .getGrantedPermissions()
        // This code ensures every required permission is present in the granted list
        return permissions.all { it in granted }
    }

    /**
     * This code provides a standard contract used to launch the system's permission request interface.
     */
    fun createPermissionRequestContract() =
        PermissionController.createRequestPermissionResultContract()

    /**
     * This code performs the retrieval of sleep session data from Health Connect for a specific time window.
     */
    suspend fun readSleepData(startTime: Instant, endTime: Instant): List<SleepSessionRecord> {
        return try {
            // This code builds a request for sleep records between the provided start and end times
            val request = ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
            // This code executes the request and returns the resulting list of records
            healthConnectClient.readRecords(request).records
        } catch (e: Exception) {
            // This code logs an error if the sleep data cannot be read from the system
            Log.e("HealthSync", "Error reading sleep data: ${e.message}")
            emptyList()
        }
    }

    /**
     * This code performs the retrieval of heart rate variability (HRV) data within the specified time range.
     */
    suspend fun readHrvData(startTime: Instant, endTime: Instant): List<HeartRateVariabilityRmssdRecord> {
        return try {
            // This code creates a read request specifically for HRV metrics
            val request = ReadRecordsRequest(
                recordType = HeartRateVariabilityRmssdRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
            // This code returns the HRV records found on the device
            healthConnectClient.readRecords(request).records
        } catch (e: Exception) {
            // This code handles any failures by logging the exception and returning an empty list
            Log.e("HealthSync", "Error reading HRV data: ${e.message}")
            emptyList()
        }
    }

    /**
     * This code performs the retrieval of resting heart rate (RHR) data from the Health Connect system.
     */
    suspend fun readRhrData(startTime: Instant, endTime: Instant): List<RestingHeartRateRecord> {
        return try {
            // This code requests resting heart rate records for the given time period
            val request = ReadRecordsRequest(
                recordType = RestingHeartRateRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
            // This code executes the read operation and provides the RHR list
            healthConnectClient.readRecords(request).records
        } catch (e: Exception) {
            // This code logs any errors encountered while fetching RHR records
            Log.e("HealthSync", "Error reading RHR data: ${e.message}")
            emptyList()
        }
    }

    /**
     * This code performs the retrieval of daily step count records from the health data store.
     */
    suspend fun readStepsData(startTime: Instant, endTime: Instant): List<StepsRecord> {
        return try {
            // This code prepares a request to fetch all step count entries in the time range
            val request = ReadRecordsRequest(
                recordType = StepsRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
            // This code returns the collection of step records retrieved from the system
            healthConnectClient.readRecords(request).records
        } catch (e: Exception) {
            // This code logs a failure message if step data retrieval is unsuccessful
            Log.e("HealthSync", "Error reading steps data: ${e.message}")
            emptyList()
        }
    }

    /**
     * This code performs a complete synchronisation of the last 30 days of health data into the application's database.
     */
    suspend fun syncToDatabase(repository: HealthDataRepository, userId: String) {
        try {
            // This code determines the 30-day synchronisation window starting from the current moment
            val now = Instant.now()
            val thirtyDaysAgo = now.minus(30, ChronoUnit.DAYS)
            
            Log.d("HealthSync", "Starting 30-day sync for user: $userId")

            // This code fetches and saves sleep data from the system into the local repository
            val sleepRecords = readSleepData(thirtyDaysAgo, now)
            Log.d("HealthSync", "Fetched ${sleepRecords.size} Sleep records")
            sleepRecords.map { record ->
                SleepRecordEntity(
                    id = record.metadata.id,
                    userId = userId,
                    startTime = record.startTime.toEpochMilli(),
                    endTime = record.endTime.toEpochMilli(),
                    durationMinutes = ChronoUnit.MINUTES.between(record.startTime, record.endTime).toInt(),
                    quality = 70, // This code uses a default quality value if none is provided
                    createdAt = record.metadata.lastModifiedTime.toEpochMilli(),
                    updatedAt = record.metadata.lastModifiedTime.toEpochMilli(),
                    syncedToCloud = false
                )
            }.forEach { 
                repository.saveSleepRecord(userId, it) 
            }

            // This code fetches HRV data and stores it locally for analysis
            val hrvRecords = readHrvData(thirtyDaysAgo, now)
            Log.d("HealthSync", "Fetched ${hrvRecords.size} HRV records")
            hrvRecords.map { record ->
                HrvRecordEntity(
                    id = record.metadata.id,
                    userId = userId,
                    timestamp = record.time.toEpochMilli(),
                    hrvMs = record.heartRateVariabilityMillis.toInt(),
                    createdAt = record.metadata.lastModifiedTime.toEpochMilli(),
                    syncedToCloud = false
                )
            }.forEach { 
                repository.saveHrvRecord(userId, it) 
            }

            // This code fetches resting heart rate data and integrates it into the app
            val rhrRecords = readRhrData(thirtyDaysAgo, now)
            Log.d("HealthSync", "Fetched ${rhrRecords.size} RHR records")
            rhrRecords.map { record ->
                com.example.movesmart.database.RhrRecordEntity(
                    id = record.metadata.id,
                    userId = userId,
                    timestamp = record.time.toEpochMilli(),
                    bpm = record.beatsPerMinute.toInt(),
                    createdAt = record.metadata.lastModifiedTime.toEpochMilli(),
                    syncedToCloud = false
                )
            }.forEach {
                repository.saveRhrRecord(userId, it)
            }

            // This code retrieves step records and groups them by date to calculate daily totals
            val stepsRecords = readStepsData(thirtyDaysAgo, now)
            Log.d("HealthSync", "Fetched ${stepsRecords.size} Step records")
            val stepsByDate = stepsRecords.groupBy {
                Instant.ofEpochMilli(it.startTime.toEpochMilli()).atZone(ZoneId.systemDefault()).toLocalDate().toString()
            }

            // This code calculates the total steps for each date and saves an activity record
            stepsByDate.forEach { (date, records) ->
                val totalSteps = records.sumOf { it.count }.toInt()
                val existingRecord = repository.getActivityRecords(userId, 100).find { it.date == date }

                val activityRecord = ActivityRecordEntity(
                    id = existingRecord?.id ?: UUID.randomUUID().toString(),
                    userId = userId,
                    date = date,
                    steps = totalSteps,
                    activityScore = (totalSteps / 100).coerceIn(0, 100),
                    caloriesBurned = (totalSteps * 0.04).toInt(),
                    createdAt = existingRecord?.createdAt ?: System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    syncedToCloud = false
                )
                repository.saveActivityRecord(userId, activityRecord)
            }
            Log.d("HealthSync", "30-day sync completed successfully")
        } catch (e: Exception) {
            // This code logs any general failures during the synchronisation process
            Log.e("HealthSync", "Sync failed: ${e.message}")
        }
    }

    /**
     * This code performs a check of the SDK status to ensure Health Connect is properly set up on the device.
     */
    fun checkHealthConnectStatus() {
        // This code retrieves the current status of the Health Connect SDK
        val status = HealthConnectClient.getSdkStatus(context)
        Log.d("HealthConnect", "SDK Status: $status")
    }
}
