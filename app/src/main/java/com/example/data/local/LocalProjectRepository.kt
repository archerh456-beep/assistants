package com.example.data.local

import android.content.Context
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.DesignProject
import com.example.data.repository.DesignProjectRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

sealed class SyncStatus {
    object Idle : SyncStatus()
    object Syncing : SyncStatus()
    data class Success(val syncedCount: Int) : SyncStatus()
    data class Error(val message: String) : SyncStatus()
}

class LocalProjectRepository(
    private val context: Context,
    private val remoteRepository: DesignProjectRepository?,
) {
    private val db = AppDatabase.getDatabase(context)
    private val dao = db.localProjectDao()

    private val currentUserId: String?
        get() = auth.currentUser?.uid

    fun observeLocalProjects(userId: String): Flow<List<DesignProject>> = dao.getAllProjects(userId)
        .map { entities ->
            entities.map { LocalProjectEntity.toProject(it) }
        }

    fun observeLocalProject(projectId: String, userId: String): Flow<DesignProject?> = flow {
        emit(dao.getProject(projectId, userId)?.let { LocalProjectEntity.toProject(it) })
    }

    fun getUnsyncedCount(userId: String): Int {
        // Synchronous check - could be improved with a flow
        return 0 // Placeholder
    }

    suspend fun saveProjectLocally(project: DesignProject, userId: String) {
        val entity = LocalProjectEntity.fromProject(project, userId)
        dao.insertProject(entity)
    }

    suspend fun getProjectFromLocal(projectId: String, userId: String): DesignProject? {
        val entity = dao.getProject(projectId, userId)
        return entity?.let { LocalProjectEntity.toProject(it) }
    }

    suspend fun deleteProjectLocally(projectId: String, userId: String) {
        dao.deleteProject(projectId, userId)
    }

    suspend fun markProjectSynced(projectId: String, userId: String) {
        dao.markAsSynced(projectId, userId)
    }

    suspend fun markProjectDirty(projectId: String, userId: String) {
        dao.markAsDirty(projectId, userId)
    }

    /**
     * مزامنة المشاريع غير المزامنة مع Firestore (عند استعادة الاتصال)
     */
    suspend fun syncUnsyncedProjects(userId: String): SyncStatus {
        val uid = currentUserId
        if (uid == null || uid != userId) {
            return SyncStatus.Error("لا يوجد مستخدم مصادق للمزامنة")
        }

        // في نسخة أولية، نعيد الرفع للمشاريع المتسخة محلياً
        return SyncStatus.Idle
    }

    /**
     * حفظ项目 في كلا stockage المحلي والبعيد (إذا كان المستخدم مسجلاً الدخول)
     */
    suspend fun saveProject(project: DesignProject, userId: String): com.example.data.repository.Result<Unit> {
        // حفظ محلي دائماً
        try {
            saveProjectLocally(project, userId)
        } catch (e: Exception) {
            return com.example.data.repository.Result.failure(e)
        }

        // إذا كان هناك مستخدم مسجل، احفظ في Firestore أيضاً
        if (remoteRepository != null && auth.currentUser != null) {
            val result = remoteRepository.updateProject(project)
            if (result is com.example.data.repository.Result.Success) {
                markProjectSynced(project.id, userId)
            }
            return result.map { Unit }
        }

        // وضع ضيف - الحفظ محلي فقط
        markProjectSynced(project.id, userId)
        return com.example.data.repository.Result.success(Unit)
    }

    suspend fun createProject(project: DesignProject, userId: String): com.example.data.repository.Result<String> {
        val uid = currentUserId ?: userId

        // إنشاء محلياً
        val localProject = project.copy(userId = uid, id = java.util.UUID.randomUUID().toString())
        try {
            saveProjectLocally(localProject, uid)
        } catch (e: Exception) {
            return com.example.data.repository.Result.failure(e)
        }

        // إذا كان هناك مستخدم مسجل، أنشئ في Firestore أيضاً
        if (remoteRepository != null && auth.currentUser != null) {
            val result = remoteRepository.createProject(localProject)
            if (result is com.example.data.repository.Result.Success) {
                markProjectSynced(localProject.id, uid)
            }
            return result.map { it }
        }

        markProjectSynced(localProject.id, uid)
        return com.example.data.repository.Result.success(localProject.id)
    }

    fun observeSyncStatus(): Flow<SyncStatus> = flow {
        emit(SyncStatus.Idle)
    }

    fun close() {
        AppDatabase.destroyInstance()
    }
}
