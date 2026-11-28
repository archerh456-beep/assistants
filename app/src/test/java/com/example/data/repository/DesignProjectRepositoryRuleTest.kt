package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.CanvasAspectRatio
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ElementType
import com.example.data.model.ProjectCategory
import com.example.data.model.SlideData
import com.example.data.model.SlideLayoutType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignProjectRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun createAndObserveProject_authenticatedOwner_succeeds() = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = DesignProjectRepository(firestore)

        val project = DesignProject(
            title = "عرض شركة المستقبل",
            category = ProjectCategory.PRESENTATION.firestoreValue,
            aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
            backgroundColorHex = "#131624",
            accentColorHex = "#22D3EE",
            slides = listOf(
                SlideData(
                    slideId = "s1",
                    title = "مرحباً بكم",
                    subtitle = "رؤية 2030 الرقمية",
                    body = "حلول تصميم متكاملة",
                    layout = SlideLayoutType.COVER.value,
                    bgHex = "#131624",
                    accentHex = "#22D3EE",
                    elements = listOf(
                        CanvasElementData(
                            id = "se1",
                            type = ElementType.CHART_BAR.value,
                            text = "نمو المبيعات",
                            assetKey = "ر1:40,ر2:70,ر3:95",
                        )
                    ),
                )
            ),
            elements = listOf(
                CanvasElementData(
                    id = "el1",
                    type = ElementType.ICON.value,
                    text = "صاروخ",
                    assetKey = "rocket",
                )
            ),
        )

        val createResult = withTimeout(DEFAULT_TIMEOUT_MS) { repository.createProject(project) }
        assertTrue(createResult.isSuccess)
        val projectId = createResult.getOrThrow()
        assertTrue(projectId.isNotBlank())

        val observed = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProjects(uid).first { list -> list.any { it.id == projectId } }
        }
        val created = observed.first { it.id == projectId }
        assertEquals("عرض شركة المستقبل", created.title)
        assertEquals(1, created.slides.size)
        assertEquals(1, created.slides.first().elements.size)
        assertEquals("ر1:40,ر2:70,ر3:95", created.slides.first().elements.first().assetKey)
        assertEquals("rocket", created.elements.first().assetKey)

        val updateResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.updateProject(created.copy(title = "عرض محدث"))
        }
        assertTrue(updateResult.isSuccess)

        val fetched = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.getProject(projectId).getOrThrow()
        }
        assertNotNull(fetched)
        assertEquals("عرض محدث", fetched?.title)

        val deleteResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.deleteProject(projectId)
        }
        assertTrue(deleteResult.isSuccess)

        val afterDelete = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.getProject(projectId).getOrThrow()
        }
        assertNull(afterDelete)
    }

    @Test
    fun observeProjects_unauthenticatedUser_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repository = DesignProjectRepository(firestore)

        var caught: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeProjects("some_uid").first()
            }
        } catch (t: Throwable) {
            caught = t
        }
        assertNotNull(caught)
        val firestoreException = generateSequence(caught) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        assertNotNull("Expected FirebaseFirestoreException, got $caught", firestoreException)
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException?.code)
    }

    private companion object {
        const val ALICE_EMAIL = "designer_alice@test.com"
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 3000L
    }
}
