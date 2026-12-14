package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.AppSettingsEntity
import com.example.data.local.entity.DepartmentEntity
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DepartmentDao {
    @Query("SELECT * FROM departments ORDER BY code ASC")
    fun observeAll(): Flow<List<DepartmentEntity>>

    @Query("SELECT * FROM departments ORDER BY code ASC")
    suspend fun getAll(): List<DepartmentEntity>

    @Query("SELECT * FROM departments WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DepartmentEntity?

    @Query("SELECT * FROM departments WHERE username = :username LIMIT 1")
    suspend fun getByUsername(username: String): DepartmentEntity?

    @Query("UPDATE departments SET password = :newPassword WHERE id = :departmentId")
    suspend fun updatePassword(departmentId: String, newPassword: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DepartmentEntity>)
}

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees ORDER BY fullName ASC")
    fun observeAll(): Flow<List<EmployeeEntity>>

    @Query("SELECT * FROM employees ORDER BY fullName ASC")
    suspend fun getAll(): List<EmployeeEntity>

    @Query("SELECT * FROM employees WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): EmployeeEntity?

    @Query("SELECT * FROM employees WHERE employeeCode = :code LIMIT 1")
    suspend fun getByCode(code: String): EmployeeEntity?

    @Query("SELECT * FROM employees WHERE departmentId = :deptId ORDER BY fullName ASC")
    fun observeByDepartment(deptId: String): Flow<List<EmployeeEntity>>

    @Update
    suspend fun update(employee: EmployeeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EmployeeEntity>)
}

@Dao
interface LeaveRequestDao {
    @Query("SELECT * FROM leave_requests ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<LeaveRequestEntity>>

    @Query("SELECT * FROM leave_requests ORDER BY createdAtEpochMs DESC")
    suspend fun getAll(): List<LeaveRequestEntity>

    @Query("SELECT * FROM leave_requests WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): LeaveRequestEntity?

    @Query(
        """
        SELECT * FROM leave_requests 
        WHERE fingerprint = :fingerprint 
        AND status IN ('PENDING_DEPT', 'DEPT_APPROVED', 'FINAL_APPROVED')
        LIMIT 1
        """
    )
    suspend fun findActiveDuplicate(fingerprint: String): LeaveRequestEntity?

    @Query(
        """
        SELECT * FROM leave_requests 
        WHERE isOfflineQueued = 1 
        OR (status = 'FINAL_APPROVED' AND cloudSyncStatus IN ('QUEUED_OFFLINE', 'SYNC_FAILED'))
        ORDER BY createdAtEpochMs ASC
        """
    )
    suspend fun getPendingSyncItems(): List<LeaveRequestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(request: LeaveRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<LeaveRequestEntity>)

    @Update
    suspend fun update(request: LeaveRequestEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id IN (:ids)")
    suspend fun markIdsAsRead(ids: List<String>)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: AppSettingsEntity)
}
