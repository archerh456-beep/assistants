package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.DesignProject
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DesignProjectRepository(
    private val db: FirebaseFirestore,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = FirebaseAuth.getInstance()

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")
    }

    private fun projectsCollection(userId: String) =
        db.collection("users").document(userId).collection("projects")

    fun observeProjects(userId: String): Flow<List<DesignProject>> = flow {
        val path = "users/$userId/projects"
        emitAll(
            projectsCollection(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DesignProject::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProject(userId: String, projectId: String): Flow<DesignProject?> = flow {
        val docRef = projectsCollection(userId).document(projectId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            DesignProject::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun getProject(projectId: String): Result<DesignProject?> {
        return try {
            val uid = requireUserId()
            val docRef = projectsCollection(uid).document(projectId)
            val snapshot = docRef.get().await()
            val project = if (snapshot.exists()) {
                snapshot.toObject(
                    DesignProject::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else {
                null
            }
            Result.success(project)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val uid = auth.currentUser?.uid ?: "unknown"
            handleFirestoreError(e, OperationType.GET, "users/$uid/projects/$projectId")
            Result.failure(e)
        }
    }

    suspend fun createProject(project: DesignProject): Result<String> {
        return try {
            val uid = requireUserId()
            // Keep the Firestore document ID identical to the ID already assigned
            // by LocalProjectRepository. Otherwise navigation opens a different ID
            // than the one stored in Room and the editor reports "project not found".
            val documentId = project.id.ifBlank { java.util.UUID.randomUUID().toString() }
            val docRef = projectsCollection(uid).document(documentId)
            val payload = mapOf(
                "userId" to uid,
                "title" to project.title.ifBlank { "مشروع تصميم جديد" }.take(120),
                "category" to project.category,
                "aspectRatio" to project.aspectRatio,
                "backgroundColorHex" to project.backgroundColorHex,
                "accentColorHex" to project.accentColorHex,
                "htmlContent" to project.htmlContent.take(200000),
                "slides" to project.slides.take(30).map { it.toMap() },
                "elements" to project.elements.take(60).map { it.toMap() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val uid = auth.currentUser?.uid ?: "unknown"
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/projects")
            Result.failure(e)
        }
    }

    suspend fun updateProject(project: DesignProject): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(project.id.isNotBlank()) { "Project ID must not be blank for update" }
            val docRef = projectsCollection(uid).document(project.id)
            val updatePayload = mapOf(
                "title" to project.title.ifBlank { "مشروع تصميم" }.take(120),
                "aspectRatio" to project.aspectRatio,
                "backgroundColorHex" to project.backgroundColorHex,
                "accentColorHex" to project.accentColorHex,
                "htmlContent" to project.htmlContent.take(200000),
                "slides" to project.slides.take(30).map { it.toMap() },
                "elements" to project.elements.take(60).map { it.toMap() },
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.update(updatePayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val uid = auth.currentUser?.uid ?: "unknown"
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/projects/${project.id}")
            Result.failure(e)
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "Project ID must not be blank for delete" }
            val docRef = projectsCollection(uid).document(projectId)
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val uid = auth.currentUser?.uid ?: "unknown"
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/projects/$projectId")
            Result.failure(e)
        }
    }
}
