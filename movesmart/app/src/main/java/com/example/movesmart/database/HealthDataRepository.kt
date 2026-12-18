/*
 * This file implements the Repository pattern, serving as the single source of truth for all health-related data in the application.
 */

package com.example.movesmart.database

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*

/**
 * This code performs the coordination between local Room storage and remote Firestore storage to ensure data consistency.
 */
class HealthDataRepository(context: Context) {

    // This code initialises the local database instance using the provided application context
    private val roomDatabase = MoveSmartDatabase.getDatabase(context)
    
    // This code creates a manager for handling all cloud-based Firestore operations
    private val firestoreManager = FirestoreManager()

    // This code provides access to the various Data Access Objects (DAOs) for the local database tables
    private val sleepDao = roomDatabase.sleepDao()
    private val hrvDao = roomDatabase.hrvDao()
    private val rhrDao = roomDatabase.rhrDao()
    private val activityDao = roomDatabase.activityDao()
    private val userProfileDao = roomDatabase.userProfileDao()
    private val energyScoreDao = roomDatabase.energyScoreDao()


    /**
     * This code performs the retrieval of sleep records, checking the local database first and falling back to the cloud if empty.
     */
    suspend fun getSleepRecords(userId: String, limit: Int = 30): List<SleepRecordEntity> {
        return withContext(Dispatchers.IO) {
            // This code attempts to fetch sleep records from the local Room database
            val localRecords = sleepDao.getAllForUser(userId)

            if (localRecords.isEmpty()) {
                // This code fetches sleep data from the cloud if no local records are found
                val cloudRecords = firestoreManager.getSleepRecords(userId, limit)
                val entities = cloudRecords.map { it.toSleepRecordEntity() }
                
                // This code caches the cloud records locally for faster future access
                sleepDao.insertAll(entities)
                return@withContext entities
            }

            // This code returns the requested number of records from the local storage
            localRecords.take(limit)
        }
    }

    /**
     * This code performs the saving of a sleep record to both the local database and the Firestore cloud.
     */
    suspend fun saveSleepRecord(userId: String, record: SleepRecordEntity): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // This code inserts the record into the local database first
                sleepDao.insert(record)
                
                // This code then attempts to synchronise the record with the cloud storage
                val success = firestoreManager.saveSleepRecord(userId, record.toMap())
                
                // This code marks the local record as synced if the cloud upload was successful
                if (success) sleepDao.markAsSynced(record.id)
                true
            } catch (e: Exception) {
                // This code prints an error if the saving process fails
                e.printStackTrace()
                false
            }
        }
    }

    /**
     * This code performs the retrieval of heart rate variability (HRV) records for the specified user.
     */
    suspend fun getHrvRecords(userId: String, limit: Int = 30): List<HrvRecordEntity> {
        return withContext(Dispatchers.IO) {
            // This code looks for HRV data in the local storage within a broad time range
            val localRecords = hrvDao.getInRange(userId, 0, System.currentTimeMillis())

            if (localRecords.isEmpty()) {
                // This code retrieves HRV history from the cloud if the local database is currently empty
                val cloudRecords = firestoreManager.getHrvRecords(userId, limit)
                val entities = cloudRecords.map { it.toHrvRecordEntity() }
                
                // This code saves the fetched cloud entries into the local Room database
                hrvDao.insertAll(entities)
                return@withContext entities
            }
            // This code returns the most recent HRV records found locally
            localRecords.take(limit)
        }
    }

    /**
     * This code performs the dual saving of an HRV record to the local and remote data stores.
     */
    suspend fun saveHrvRecord(userId: String, record: HrvRecordEntity): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // This code commits the HRV entry to the local SQLite database
                hrvDao.insert(record)
                
                // This code then pushes the HRV data to the user's cloud collection
                val success = firestoreManager.saveHrvRecord(userId, record.toMap())
                
                // This code updates the local sync status upon successful cloud storage
                if (success) hrvDao.markAsSynced(record.id)
                true
            } catch (e: Exception) {
                // This code handles any failures during the HRV saving process
                e.printStackTrace()
                false
            }
        }
    }

    /**
     * This code performs the retrieval of resting heart rate (RHR) records from the best available source.
     */
    suspend fun getRhrRecords(userId: String, limit: Int = 30): List<RhrRecordEntity> {
        return withContext(Dispatchers.IO) {
            // This code checks for existing RHR records in the local Room database
            val localRecords = rhrDao.getInRange(userId, 0, System.currentTimeMillis())

            if (localRecords.isEmpty()) {
                // This code downloads RHR records from Firestore if local storage has no data
                val cloudRecords = firestoreManager.getRhrRecords(userId, limit)
                val entities = cloudRecords.map { it.toRhrRecordEntity() }
                
                // This code populates the local database with the retrieved cloud data
                rhrDao.insertAll(entities)
                return@withContext entities
            }
            // This code provides the RHR data directly from the local cache
            localRecords.take(limit)
        }
    }

    /**
     * This code performs the saving of a resting heart rate record to both local and cloud storage.
     */
    suspend fun saveRhrRecord(userId: String, record: RhrRecordEntity): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // This code writes the RHR record into the local database
                rhrDao.insert(record)
                
                // This code synchronises the RHR data with the Firestore cloud
                val success = firestoreManager.saveRhrRecord(userId, record.toMap())
                
                // This code confirms the sync in the local database if successful
                if (success) rhrDao.markAsSynced(record.id)
                true
            } catch (e: Exception) {
                // This code catches any errors during the RHR record storage
                e.printStackTrace()
                false
            }
        }
    }

    /**
     * This code performs the retrieval of activity history, such as step counts, for the user.
     */
    suspend fun getActivityRecords(userId: String, limit: Int = 30): List<ActivityRecordEntity> {
        return withContext(Dispatchers.IO) {
            // This code fetches recent activity records from the local Room database
            val localRecords = activityDao.getRecent(userId, limit)

            if (localRecords.isEmpty()) {
                // This code attempts to recover activity history from the cloud if local data is missing
                val cloudRecords = firestoreManager.getActivityRecords(userId, limit)
                val entities = cloudRecords.map { it.toActivityRecordEntity() }
                
                // This code stores the cloud activity data into the local SQLite database
                activityDao.insertAll(entities)
                return@withContext entities
            }

            // This code returns the list of activity records stored locally
            localRecords
        }
    }

    /**
     * This code performs the saving of a daily activity record to both local and remote databases.
     */
    suspend fun saveActivityRecord(userId: String, record: ActivityRecordEntity): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // This code inserts the activity record into the local Room database
                activityDao.insert(record)
                
                // This code then uploads the activity record to the Firestore cloud
                val success = firestoreManager.saveActivityRecord(userId, record.toMap())
                
                // This code updates the local sync flag if the cloud upload was a success
                if (success) activityDao.markAsSynced(record.id)
                true
            } catch (e: Exception) {
                // This code handles any exceptions that occur during activity saving
                e.printStackTrace()
                false
            }
        }
    }

    /**
     * This code performs the retrieval of a user's personal profile information.
     */
    suspend fun getUserProfile(userId: String): UserProfileEntity? {
        return withContext(Dispatchers.IO) {
            // This code looks for the user profile in the local database
            val localProfile = userProfileDao.getProfile(userId)

            if (localProfile == null) {
                // This code fetches the profile from the cloud if it isn't found locally
                val cloudProfile = firestoreManager.getUserProfile(userId)
                cloudProfile?.let {
                    val entity = it.toUserProfileEntity()
                    
                    // This code caches the cloud profile locally for future use
                    userProfileDao.insert(entity)
                    return@withContext entity
                }
            }

            // This code returns the profile found in local storage
            localProfile
        }
    }

    /**
     * This code performs the saving of a user's profile to both the local and cloud repositories.
     */
    suspend fun saveUserProfile(userId: String, profile: UserProfileEntity): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // This code updates the user profile in the local SQLite database
                userProfileDao.insert(profile)
                
                // This code pushes the profile updates to the Firestore cloud
                val success = firestoreManager.saveUserProfile(userId, profile.toMap())
                
                // This code marks the local profile as synced with the cloud
                if (success) userProfileDao.markAsSynced(userId)
                true
            } catch (e: Exception) {
                // This code logs any errors during the profile saving process
                e.printStackTrace()
                false
            }
        }
    }

    /**
     * This code performs the retrieval of recent daily energy scores calculated for the user.
     */
    suspend fun getRecentEnergyScores(userId: String, limit: Int = 30): List<EnergyScoreEntity> {
        return withContext(Dispatchers.IO) {
            // This code fetches the energy score history directly from the local database
            energyScoreDao.getRecent(userId, limit)
        }
    }

    /**
     * This code performs the saving of a newly calculated daily energy score to local and cloud storage.
     */
    suspend fun saveEnergyScore(userId: String, score: EnergyScoreEntity): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // This code inserts the energy score into the local Room database
                energyScoreDao.insert(score)
                
                // This code synchronises the calculated score with the user's Firestore records
                val success = firestoreManager.saveEnergyScore(userId, score.toMap())
                
                // This code updates the local sync flag if the score was successfully uploaded
                if (success) energyScoreDao.markAsSynced(score.id)
                true
            } catch (e: Exception) {
                // This code handles any failures in saving the energy score
                e.printStackTrace()
                false
            }
        }
    }

    /**
     * This code performs a full synchronisation of all local biometric data to the Firestore cloud.
     */
    suspend fun archiveOldData(userId: String) {
        withContext(Dispatchers.IO) {
            try {
                // This code logs the start of a comprehensive cloud push for all data types
                android.util.Log.d("HealthSync", "Starting full biometric push for $userId")

                // This code synchronises all existing RHR records to the cloud
                val allRhr = rhrDao.getInRange(userId, 0, System.currentTimeMillis())
                allRhr.forEach { firestoreManager.saveRhrRecord(userId, it.toMap()) }
                
                // This code synchronises all existing HRV records to the cloud
                val allHrv = hrvDao.getInRange(userId, 0, System.currentTimeMillis())
                allHrv.forEach { firestoreManager.saveHrvRecord(userId, it.toMap()) }

                // This code synchronises all existing sleep records to the cloud
                val allSleep = sleepDao.getAllForUser(userId)
                allSleep.forEach { firestoreManager.saveSleepRecord(userId, it.toMap()) }

                // This code synchronises recent activity records to the cloud
                val allActivities = activityDao.getRecent(userId, 100)
                allActivities.forEach { activity ->
                    firestoreManager.saveActivityRecord(userId, activity.toMap())
                }

                // This code synchronises recent daily energy scores to the cloud
                val allScores = energyScoreDao.getRecent(userId, 100)
                allScores.forEach { score ->
                    firestoreManager.saveEnergyScore(userId, score.toMap())
                }

                // This code logs the successful completion of the full data push
                android.util.Log.d("HealthSync", "Full biometric push complete for $userId")
            } catch (e: Exception) {
                // This code reports any errors that occur during the massive sync operation
                android.util.Log.e("HealthSync", "Full push error: ${e.message}")
            }
        }
    }


    /**
     * This code performs a conversion from a Firestore data map into a local SleepRecordEntity object.
     */
    private fun Map<String, Any?>.toSleepRecordEntity() = SleepRecordEntity(
        id = this["id"] as String,
        userId = this["userId"] as String,
        startTime = (this["startTime"] as Number).toLong(),
        endTime = (this["endTime"] as Number).toLong(),
        durationMinutes = (this["durationMinutes"] as Number).toInt(),
        quality = (this["quality"] as Number).toInt(),
        createdAt = (this["createdAt"] as Number).toLong(),
        updatedAt = (this["updatedAt"] as Number).toLong(),
        syncedToCloud = true
    )

    /**
     * This code performs a conversion from a local SleepRecordEntity into a map suitable for Firestore storage.
     */
    private fun SleepRecordEntity.toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "userId" to userId,
        "startTime" to startTime,
        "endTime" to endTime,
        "durationMinutes" to durationMinutes,
        "quality" to quality,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )

    /**
     * This code performs a conversion from a Firestore map into a local HrvRecordEntity.
     */
    private fun Map<String, Any?>.toHrvRecordEntity() = HrvRecordEntity(
        id = this["id"] as String,
        userId = this["userId"] as String,
        timestamp = (this["timestamp"] as Number).toLong(),
        hrvMs = (this["hrvMs"] as Number).toInt(),
        createdAt = (this["createdAt"] as Number).toLong(),
        syncedToCloud = true
    )

    /**
     * This code performs a conversion from a local HrvRecordEntity into a map for cloud storage.
     */
    private fun HrvRecordEntity.toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "userId" to userId,
        "timestamp" to timestamp,
        "hrvMs" to hrvMs,
        "createdAt" to createdAt
    )

    /**
     * This code performs a conversion from a Firestore map into a local RhrRecordEntity.
     */
    private fun Map<String, Any?>.toRhrRecordEntity() = RhrRecordEntity(
        id = this["id"] as String,
        userId = this["userId"] as String,
        timestamp = (this["timestamp"] as Number).toLong(),
        bpm = (this["bpm"] as Number).toInt(),
        createdAt = (this["createdAt"] as Number).toLong(),
        syncedToCloud = true
    )

    /**
     * This code performs a conversion from a local RhrRecordEntity into a map for cloud storage.
     */
    private fun RhrRecordEntity.toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "userId" to userId,
        "timestamp" to timestamp,
        "bpm" to bpm,
        "createdAt" to createdAt
    )

    /**
     * This code performs a conversion from a Firestore map into a local ActivityRecordEntity.
     */
    private fun Map<String, Any?>.toActivityRecordEntity() = ActivityRecordEntity(
        id = this["id"] as String,
        userId = this["userId"] as String,
        date = this["date"] as String,
        steps = (this["steps"] as Number).toInt(),
        activityScore = (this["activityScore"] as Number).toInt(),
        caloriesBurned = (this["caloriesBurned"] as Number).toInt(),
        createdAt = (this["createdAt"] as Number).toLong(),
        updatedAt = (this["updatedAt"] as Number).toLong(),
        syncedToCloud = true
    )

    /**
     * This code performs a conversion from a local ActivityRecordEntity into a map for cloud storage.
     */
    private fun ActivityRecordEntity.toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "userId" to userId,
        "date" to date,
        "steps" to steps,
        "activityScore" to activityScore,
        "caloriesBurned" to caloriesBurned,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )

    /**
     * This code performs a conversion from a Firestore map into a local UserProfileEntity.
     */
    private fun Map<String, Any?>.toUserProfileEntity() = UserProfileEntity(
        userId = this["userId"] as String,
        email = this["email"] as String,
        displayName = this["displayName"] as? String,
        createdAt = (this["createdAt"] as Number).toLong(),
        updatedAt = (this["updatedAt"] as Number).toLong(),
        syncedToCloud = true
    )

    /**
     * This code performs a conversion from a local UserProfileEntity into a map for cloud storage.
     */
    private fun UserProfileEntity.toMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "email" to email,
        "displayName" to (displayName ?: ""),
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )

    /**
     * This code performs a conversion from a local EnergyScoreEntity into a map for cloud storage.
     */
    private fun EnergyScoreEntity.toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "userId" to userId,
        "date" to date,
        "totalScore" to totalScore,
        "sleepScore" to sleepScore,
        "recoveryScore" to recoveryScore,
        "activityScore" to activityScore,
        "level" to level,
        "createdAt" to createdAt
    )
}
