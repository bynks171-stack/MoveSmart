/*
 * This file defines the local Room database schema and provides the Data Access Objects (DAOs) for interacting with the SQLite storage.
 */

package com.example.movesmart.database

import android.content.Context
import androidx.room.*
import java.time.LocalDate

// ==================== ENTITIES ====================

/**
 * This code defines how a sleep record is stored, including when it started, when it ended, and the quality of sleep.
 */
@Entity(tableName = "sleep_records")
data class SleepRecordEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val startTime: Long,
    val endTime: Long,
    val durationMinutes: Int,
    val quality: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val syncedToCloud: Boolean = false,
)

/**
 * This code defines how heart rate variability (HRV) is stored, which helps track stress and recovery levels.
 */
@Entity(tableName = "hrv_records")
data class HrvRecordEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val timestamp: Long,
    val hrvMs: Int,
    val createdAt: Long,
    val syncedToCloud: Boolean = false
)

/**
 * This code defines how resting heart rate (RHR) is stored, providing a baseline for cardiovascular recovery.
 */
@Entity(tableName = "rhr_records")
data class RhrRecordEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val timestamp: Long,
    val bpm: Int,
    val createdAt: Long,
    val syncedToCloud: Boolean = false
)

/**
 * This code defines how daily activity is stored, including step counts, activity scores, and calories burned.
 */
@Entity(tableName = "activity_records")
data class ActivityRecordEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val date: String,
    val steps: Int,
    val activityScore: Int,
    val caloriesBurned: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val syncedToCloud: Boolean = false,
)

/**
 * This code defines how a user's personal profile is stored, including their name, age, height, and fitness goals.
 */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val email: String,
    val displayName: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val syncedToCloud: Boolean = false,
)

/**
 * This code defines how the daily energy score is stored, showing how ready you are for the day based on sleep and activity.
 */
@Entity(tableName = "energy_scores")
data class EnergyScoreEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val date: String,
    val totalScore: Int,
    val sleepScore: Int,
    val recoveryScore: Int,
    val activityScore: Int,
    val level: String,
    val createdAt: Long,
    val syncedToCloud: Boolean = false
)

// ==================== DAOs ====================

/**
 * This code defines the database access object (DAO) for sleep records, enabling local SQLite queries for sleep data.
 */
@Dao
interface SleepDao {
    // This code retrieves all sleep records for a specific user, ordered by the most recent start time
    @Query("SELECT * FROM sleep_records WHERE userId = :userId ORDER BY startTime DESC")
    suspend fun getAllForUser(userId: String): List<SleepRecordEntity>

    // This code fetches sleep records that fall within a specific time range for a user
    @Query("SELECT * FROM sleep_records WHERE userId = :userId AND startTime >= :startTime AND startTime <= :endTime ORDER BY startTime DESC")
    suspend fun getInRange(userId: String, startTime: Long, endTime: Long): List<SleepRecordEntity>

    // This code identifies all sleep records that have not yet been synchronised with the cloud
    @Query("SELECT * FROM sleep_records WHERE syncedToCloud = 0")
    suspend fun getUnsyncedRecords(): List<SleepRecordEntity>

    // This code performs the insertion or replacement of a single sleep record in the database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: SleepRecordEntity)

    // This code performs a bulk insertion of multiple sleep records at once
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<SleepRecordEntity>)

    // This code performs an update on an existing sleep record in the database
    @Update
    suspend fun update(record: SleepRecordEntity)

    // This code updates the synchronisation status for a specific sleep record
    @Query("UPDATE sleep_records SET syncedToCloud = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    // This code performs the deletion of a specific sleep record from the table
    @Delete
    suspend fun delete(record: SleepRecordEntity)

    // This code performs a complete clear of all sleep records belonging to a particular user
    @Query("DELETE FROM sleep_records WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

/**
 * This code defines the database access object (DAO) for HRV records, allowing for local storage and retrieval of recovery metrics.
 */
@Dao
interface HrvDao {
    // This code retrieves the absolute latest HRV record for a given user
    @Query("SELECT * FROM hrv_records WHERE userId = :userId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(userId: String): HrvRecordEntity?

    // This code fetches all HRV records within a specified time window for a user
    @Query("SELECT * FROM hrv_records WHERE userId = :userId AND timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    suspend fun getInRange(userId: String, startTime: Long, endTime: Long): List<HrvRecordEntity>

    // This code calculates the average HRV value for a user from a certain point in time onwards
    @Query("SELECT AVG(hrvMs) FROM hrv_records WHERE userId = :userId AND timestamp >= :startTime")
    suspend fun getAverageHrv(userId: String, startTime: Long): Float?

    // This code identifies all HRV entries that are currently pending a cloud sync
    @Query("SELECT * FROM hrv_records WHERE syncedToCloud = 0")
    suspend fun getUnsyncedRecords(): List<HrvRecordEntity>

    // This code performs the insertion or update of an HRV record in the SQLite table
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: HrvRecordEntity)

    // This code performs a bulk insertion of several HRV records into the database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<HrvRecordEntity>)

    // This code marks a specific HRV record as successfully synchronised with the cloud
    @Query("UPDATE hrv_records SET syncedToCloud = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    // This code performs a complete deletion of all HRV data for a specific user
    @Query("DELETE FROM hrv_records WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

/**
 * This code defines the database access object (DAO) for RHR records, providing local management of resting heart rate data.
 */
@Dao
interface RhrDao {
    // This code retrieves the most recent resting heart rate record for the user
    @Query("SELECT * FROM rhr_records WHERE userId = :userId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(userId: String): RhrRecordEntity?

    // This code fetches RHR records that occurred within the specified start and end times
    @Query("SELECT * FROM rhr_records WHERE userId = :userId AND timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    suspend fun getInRange(userId: String, startTime: Long, endTime: Long): List<RhrRecordEntity>

    // This code identifies RHR records that have not been uploaded to the cloud yet
    @Query("SELECT * FROM rhr_records WHERE syncedToCloud = 0")
    suspend fun getUnsyncedRecords(): List<RhrRecordEntity>

    // This code performs the insertion or replacement of a resting heart rate entry
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: RhrRecordEntity)

    // This code performs the bulk insertion of multiple RHR entries at once
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<RhrRecordEntity>)

    // This code updates the cloud sync flag for a specific RHR record
    @Query("UPDATE rhr_records SET syncedToCloud = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    // This code performs the deletion of all RHR records associated with a specific user
    @Query("DELETE FROM rhr_records WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

/**
 * This code provides the tools to manage activity records, allowing for the storage and analysis of daily movement data.
 */
@Dao
interface ActivityDao {
    // This code retrieves the most recent activity records for a user up to a specified limit
    @Query("SELECT * FROM activity_records WHERE userId = :userId ORDER BY date DESC LIMIT :limit")
    suspend fun getRecent(userId: String, limit: Int = 30): List<ActivityRecordEntity>

    // This code fetches the specific activity data for a single given date
    @Query("SELECT * FROM activity_records WHERE userId = :userId AND date = :date")
    suspend fun getForDate(userId: String, date: String): ActivityRecordEntity?

    // This code calculates the total number of steps taken by a user within a certain date range
    @Query("SELECT SUM(steps) FROM activity_records WHERE userId = :userId AND date >= :startDate AND date <= :endDate")
    suspend fun getTotalStepsInRange(userId: String, startDate: String, endDate: String): Int?

    // This code identifies activity records that still need to be pushed to the cloud
    @Query("SELECT * FROM activity_records WHERE syncedToCloud = 0")
    suspend fun getUnsyncedRecords(): List<ActivityRecordEntity>

    // This code performs the insertion or update of a daily activity entry
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ActivityRecordEntity)

    // This code performs a batch insertion of multiple activity records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<ActivityRecordEntity>)

    // This code updates the contents of an existing activity record
    @Update
    suspend fun update(record: ActivityRecordEntity)

    // This code confirms that a specific activity record has been synchronised with Firestore
    @Query("UPDATE activity_records SET syncedToCloud = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    // This code performs the deletion of all activity history for a particular user
    @Query("DELETE FROM activity_records WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

/**
 * This code provides the tools to manage the user's personal profile within the local database.
 */
@Dao
interface UserProfileDao {
    // This code retrieves the complete profile for a user based on their unique ID
    @Query("SELECT * FROM user_profile WHERE userId = :userId")
    suspend fun getProfile(userId: String): UserProfileEntity?

    // This code identifies user profile entries that have local changes not yet in the cloud
    @Query("SELECT * FROM user_profile WHERE syncedToCloud = 0")
    suspend fun getUnsyncedProfiles(): List<UserProfileEntity>

    // This code performs the insertion or replacement of a user profile record
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: UserProfileEntity)

    // This code updates an existing user profile's information
    @Update
    suspend fun update(profile: UserProfileEntity)

    // This code marks the user's local profile as being in sync with the remote version
    @Query("UPDATE user_profile SET syncedToCloud = 1 WHERE userId = :userId")
    suspend fun markAsSynced(userId: String)

    // This code performs the deletion of a specific user profile from the database
    @Delete
    suspend fun delete(profile: UserProfileEntity)
}

/**
 * This code provides the tools to manage daily energy scores, tracking the user's readiness over time.
 */
@Dao
interface EnergyScoreDao {
    // This code retrieves a history of recent daily energy scores for the user
    @Query("SELECT * FROM energy_scores WHERE userId = :userId ORDER BY date DESC LIMIT :limit")
    suspend fun getRecent(userId: String, limit: Int = 30): List<EnergyScoreEntity>

    // This code fetches the specific energy score calculated for a particular date
    @Query("SELECT * FROM energy_scores WHERE userId = :userId AND date = :date")
    suspend fun getForDate(userId: String, date: String): EnergyScoreEntity?

    // This code performs the insertion of a newly calculated daily energy score
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(score: EnergyScoreEntity)

    // This code updates the sync flag for an energy score record once uploaded to the cloud
    @Query("UPDATE energy_scores SET syncedToCloud = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    // This code performs the deletion of scores older than a specified date to manage storage
    @Query("DELETE FROM energy_scores WHERE userId = :userId AND date < :date")
    suspend fun deleteOlderThan(userId: String, date: String)

    // This code retrieves a list of energy scores that are older than the provided date
    @Query("SELECT * FROM energy_scores WHERE userId = :userId AND date < :date")
    suspend fun getOlderThan(userId: String, date: String): List<EnergyScoreEntity>
}

// ==================== DATABASE ====================

/**
 * This code defines the main entry point for the local Room database, configuring the included tables and versioning.
 */
@Database(
    entities = [
        SleepRecordEntity::class,
        HrvRecordEntity::class,
        RhrRecordEntity::class,
        ActivityRecordEntity::class,
        UserProfileEntity::class,
        EnergyScoreEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class MoveSmartDatabase : RoomDatabase() {
    // This code defines the abstract methods to obtain the various DAOs for the application
    abstract fun sleepDao(): SleepDao
    abstract fun hrvDao(): HrvDao
    abstract fun rhrDao(): RhrDao
    abstract fun activityDao(): ActivityDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun energyScoreDao(): EnergyScoreDao


    /**
     * This code defines a thread-safe singleton pattern to ensure only one database instance exists at a time.
     */
    companion object {
        @Volatile
        private var INSTANCE: MoveSmartDatabase? = null

        // This code performs the initialisation of the database if it doesn't already exist
        fun getDatabase(context: Context): MoveSmartDatabase {
            return INSTANCE ?: synchronized(this) {
                // This code builds the Room database with a destructive migration strategy for development simplicity
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MoveSmartDatabase::class.java,
                    "movesmart_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
