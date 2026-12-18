/*
 * This file handles all direct interactions with Google Cloud Firestore, managing the remote synchronisation of user health data.
 */

package com.example.movesmart.database

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.util.*

/**
 * This code defines the FirestoreManager class which provides methods to save and retrieve data from the Firebase cloud database.
 */
class FirestoreManager {

    // This code initialises the Firestore instance to allow database operations
    private val firestore = FirebaseFirestore.getInstance()

    // This code defines the constant names for various collections stored in Firestore
    companion object {
        const val USERS_COLLECTION = "users"
        const val SLEEP_RECORDS = "sleep_records"
        const val HRV_RECORDS = "hrv_records"
        const val RHR_RECORDS = "rhr_records"
        const val ACTIVITY_RECORDS = "activity_records"
        const val ENERGY_SCORES = "energy_scores"
        const val ARCHIVES = "archives"
    }

    /**
     * This code performs the saving or updating of a user's profile information within the Firestore cloud storage.
     */
    suspend fun saveUserProfile(userId: String, profile: Map<String, Any>): Boolean {
        return try {
            // This code logs the attempt to save the profile for the specific user
            android.util.Log.d("FirestoreSync", "Saving profile for user: $userId")
            
            // This code targets the users collection and uses a merge option to avoid overwriting existing fields
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .set(profile, SetOptions.merge())
                .await()
            true
        } catch (e: Exception) {
            // This code logs any errors that occur during the profile saving process
            android.util.Log.e("FirestoreSync", "Error saving profile: ${e.message}")
            false
        }
    }

    /**
     * This code performs the retrieval of a specific user's profile data from the Firestore collection.
     */
    suspend fun getUserProfile(userId: String): Map<String, Any>? {
        return try {
            // This code fetches the document associated with the provided user ID
            val document = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .await()
            document.data
        } catch (e: Exception) {
            // This code prints the stack trace if an error occurs during retrieval
            e.printStackTrace()
            null
        }
    }

    /**
     * This code performs the upload of a user's sleep record to their dedicated sub-collection in Firestore.
     */
    suspend fun saveSleepRecord(userId: String, record: Map<String, Any>): Boolean {
        return try {
            // This code determines a unique identifier for the record, creating one if it doesn't exist
            val recordId = record["id"] as? String ?: UUID.randomUUID().toString()
            android.util.Log.d("FirestoreSync", "Saving Sleep record: $recordId")
            
            // This code pushes the sleep data map to the cloud under the user's sleep_records sub-collection
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(SLEEP_RECORDS)
                .document(recordId)
                .set(record)
                .await()
            true
        } catch (e: Exception) {
            // This code logs a failure message if the sleep record cannot be saved
            android.util.Log.e("FirestoreSync", "Error saving Sleep: ${e.message}")
            false
        }
    }

    /**
     * This code performs the fetching of the most recent sleep records for a specific user from the Firestore cloud.
     */
    suspend fun getSleepRecords(userId: String, limit: Int = 30): List<Map<String, Any>> {
        return try {
            // This code queries the sleep records, ordering them by start time to get the latest entries first
            val snapshot = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(SLEEP_RECORDS)
                .orderBy("startTime", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()
            snapshot.documents.mapNotNull { it.data }
        } catch (e: Exception) {
            // This code handles any query failures by returning an empty list
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * This code performs the upload of a single heart rate variability (HRV) record to the cloud.
     */
    suspend fun saveHrvRecord(userId: String, record: Map<String, Any>): Boolean {
        return try {
            // This code ensures each HRV entry has a unique ID for storage in Firestore
            val recordId = record["id"] as? String ?: UUID.randomUUID().toString()
            android.util.Log.d("FirestoreSync", "Saving HRV record: $recordId")
            
            // This code saves the HRV map to the user's hrv_records sub-collection in the cloud
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(HRV_RECORDS)
                .document(recordId)
                .set(record)
                .await()
            true
        } catch (e: Exception) {
            // This code logs the error if the HRV record fails to upload
            android.util.Log.e("FirestoreSync", "Error saving HRV: ${e.message}")
            false
        }
    }

    /**
     * This code performs the retrieval of the most recent HRV records from the user's cloud collection.
     */
    suspend fun getHrvRecords(userId: String, limit: Int = 30): List<Map<String, Any>> {
        return try {
            // This code fetches HRV data sorted by timestamp to show the most recent recovery status
            val snapshot = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(HRV_RECORDS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()
            snapshot.documents.mapNotNull { it.data }
        } catch (e: Exception) {
            // This code ensures the application doesn't crash if the HRV fetch fails
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * This code performs the upload of a single resting heart rate (RHR) record to the user's cloud database.
     */
    suspend fun saveRhrRecord(userId: String, record: Map<String, Any>): Boolean {
        return try {
            // This code generates or retrieves the ID for the RHR record to ensure it is stored correctly
            val recordId = record["id"] as? String ?: UUID.randomUUID().toString()
            android.util.Log.d("FirestoreSync", "Saving RHR record: $recordId")
            
            // This code writes the RHR data to the cloud sub-collection for the current user
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(RHR_RECORDS)
                .document(recordId)
                .set(record)
                .await()
            true
        } catch (e: Exception) {
            // This code reports an error if the RHR data cannot be synchronised
            android.util.Log.e("FirestoreSync", "Error saving RHR: ${e.message}")
            false
        }
    }

    /**
     * This code performs the retrieval of the latest resting heart rate records from Firestore.
     */
    suspend fun getRhrRecords(userId: String, limit: Int = 30): List<Map<String, Any>> {
        return try {
            // This code retrieves the RHR history sorted by the most recent timestamp
            val snapshot = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(RHR_RECORDS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()
            snapshot.documents.mapNotNull { it.data }
        } catch (e: Exception) {
            // This code handles exceptions by providing an empty list of RHR records
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * This code performs the upload of a daily activity record, such as step counts, to the cloud.
     */
    suspend fun saveActivityRecord(userId: String, record: Map<String, Any>): Boolean {
        return try {
            // This code assigns a unique identifier to the activity record for cloud storage
            val recordId = record["id"] as? String ?: UUID.randomUUID().toString()
            android.util.Log.d("FirestoreSync", "Saving Activity record: $recordId")
            
            // This code saves the activity data to the cloud under the user's activity sub-collection
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(ACTIVITY_RECORDS)
                .document(recordId)
                .set(record)
                .await()
            true
        } catch (e: Exception) {
            // This code logs the failure if the activity record cannot be uploaded
            android.util.Log.e("FirestoreSync", "Error saving Activity: ${e.message}")
            false
        }
    }

    /**
     * This code performs the fetching of activity history for a specific user from the Firestore database.
     */
    suspend fun getActivityRecords(userId: String, limit: Int = 30): List<Map<String, Any>> {
        return try {
            // This code queries activity data, ordering it by date to provide a chronological history
            val snapshot = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(ACTIVITY_RECORDS)
                .orderBy("date", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()
            snapshot.documents.mapNotNull { it.data }
        } catch (e: Exception) {
            // This code returns an empty list if the activity history cannot be retrieved
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * This code performs the saving of a calculated daily energy score to the user's Firestore collection.
     */
    suspend fun saveEnergyScore(userId: String, score: Map<String, Any>): Boolean {
        return try {
            // This code identifies the score record with a unique ID for cloud storage
            val recordId = score["id"] as? String ?: UUID.randomUUID().toString()
            android.util.Log.d("FirestoreSync", "Saving Energy Score: $recordId")
            
            // This code writes the energy score map to the cloud under the user's score sub-collection
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(ENERGY_SCORES)
                .document(recordId)
                .set(score)
                .await()
            true
        } catch (e: Exception) {
            // This code reports an error if the energy score cannot be saved remotely
            android.util.Log.e("FirestoreSync", "Error saving Energy Score: ${e.message}")
            false
        }
    }

    /**
     * This code performs the moving of older health data into an archive collection for long-term storage.
     */
    suspend fun archiveData(userId: String, collectionName: String, data: Map<String, Any>): Boolean {
        return try {
            // This code ensures archived data maintains its unique identity in the archive section
            val recordId = data["id"] as? String ?: UUID.randomUUID().toString()
            
            // This code places the data into a history sub-collection within the archive area
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(ARCHIVES)
                .document(collectionName)
                .collection("history")
                .document(recordId)
                .set(data)
                .await()
            true
        } catch (e: Exception) {
            // This code prints the error details if the archiving process fails
            e.printStackTrace()
            false
        }
    }

    /**
     * This code performs a full deletion of all data associated with a user in Firestore.
     */
    suspend fun deleteUserData(userId: String): Boolean {
        return try {
            // This code lists all the collections that need to be cleared for the user
            val collections = listOf(
                SLEEP_RECORDS,
                HRV_RECORDS,
                RHR_RECORDS,
                ACTIVITY_RECORDS,
                ENERGY_SCORES,
                ARCHIVES
            )

            // This code iterates through each sub-collection and deletes every document found
            collections.forEach { collectionName ->
                val snapshot = firestore.collection(USERS_COLLECTION)
                    .document(userId)
                    .collection(collectionName)
                    .get()
                    .await()

                snapshot.documents.forEach { it.reference.delete().await() }
            }

            // This code finally deletes the main user document itself
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .delete()
                .await()

            true
        } catch (e: Exception) {
            // This code logs the failure if user data cannot be completely removed
            e.printStackTrace()
            false
        }
    }
}
