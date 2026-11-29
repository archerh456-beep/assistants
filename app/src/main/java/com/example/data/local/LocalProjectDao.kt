package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalProjectDao {
    @Query("SELECT * FROM local_projects WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getAllProjects(userId: String): Flow<List<LocalProjectEntity>>

    @Query("SELECT * FROM local_projects WHERE id = :projectId AND userId = :userId")
    suspend fun getProject(projectId: String, userId: String): LocalProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: LocalProjectEntity)

    @Update
    suspend fun updateProject(project: LocalProjectEntity)

    @Query("DELETE FROM local_projects WHERE id = :projectId AND userId = :userId")
    suspend fun deleteProject(projectId: String, userId: String)

    @Query("SELECT * FROM local_projects WHERE userId = :userId AND isSynced = 0")
    fun getUnsyncedProjects(userId: String): Flow<List<LocalProjectEntity>>

    @Query("UPDATE local_projects SET isSynced = 1, isDirty = 0 WHERE id = :projectId AND userId = :userId")
    suspend fun markAsSynced(projectId: String, userId: String)

    @Query("UPDATE local_projects SET isDirty = 1 WHERE id = :projectId AND userId = :userId")
    suspend fun markAsDirty(projectId: String, userId: String)

    @Query("DELETE FROM local_projects WHERE userId = :userId")
    suspend fun deleteAllProjects(userId: String)
}
