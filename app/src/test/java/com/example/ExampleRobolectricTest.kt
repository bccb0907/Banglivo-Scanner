package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DocumentRepository
import com.example.model.DocumentCategory
import com.example.model.ScannedDocument
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context verifies Banglivo Scanner`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Banglivo Scanner", appName)
  }

  @Test
  fun `repository contains initial sample documents`() {
    val docs = DocumentRepository.documents.value
    assertTrue("Initial docs should not be empty", docs.isNotEmpty())
    val nidDoc = docs.find { it.category == DocumentCategory.ID_CARD }
    assertNotNull("Should contain NID card sample", nidDoc)
  }

  @Test
  fun `repository can add and delete documents`() {
    val initialCount = DocumentRepository.documents.value.size
    val testDoc = ScannedDocument(
      title = "Test Robolectric Doc",
      category = DocumentCategory.PDF
    )
    DocumentRepository.addDocument(testDoc)
    assertEquals(initialCount + 1, DocumentRepository.documents.value.size)

    DocumentRepository.deleteDocument(testDoc.id)
    assertEquals(initialCount, DocumentRepository.documents.value.size)
  }

  @Test
  fun `repository cloud sync updates documents status`() {
    DocumentRepository.triggerSync()
    val allSynced = DocumentRepository.documents.value.all { it.isSynced }
    assertTrue("All documents should be marked as synced after triggerSync", allSynced)
  }
}
