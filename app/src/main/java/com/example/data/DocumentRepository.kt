package com.example.data

import com.example.R
import com.example.model.DocumentCategory
import com.example.model.EnhanceMode
import com.example.model.ScannedDocument
import com.example.model.ScannedPage
import com.example.model.ScannerSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object DocumentRepository {

    private val sampleBanglaText = """
গণপ্রজাতন্ত্রী বাংলাদেশ সরকার
GOVERNMENT OF THE PEOPLE'S REPUBLIC OF BANGLADESH
জাতীয় পরিচয়পত্র / National ID Card

নাম: মোহাম্মদ রফিকুল ইসলাম
Name: Mohammad Rafiqul Islam
পিতা: মোহাম্মদ করিম উদ্দিন
মাতা: ফাতেমা বেগম
জন্ম তারিখ / Date of Birth: 12 Mar 1990
আইডি নং / NID NO: 19902692019000123
রক্তের গ্রুপ / Blood Group: B+
ঠিকানা: বাসা নং- ৪২, রোড- ৭, ধানমন্ডি, ঢাকা- ১২০৯
প্রদানকারী কর্তৃপক্ষ: নির্বাচন কমিশন সচিবালয়
    """.trimIndent()

    private val sampleAcademicCertText = """
ঢাকা বিশ্ববিদ্যালয় / UNIVERSITY OF DHAKA
সার্টিফিকেট অফ একাডেমিক রেকর্ড / Certificate of Academic Record

অনুষদ: বিজ্ঞান অনুষদ (Faculty of Science)
বিভাগ: কম্পিউটার বিজ্ঞান ও প্রকৌশল (Computer Science & Engineering)
পরীক্ষার সাল: ২০২৩ (Year of Examination: 2023)
ফলাফল: সিজিপিএ ৩.৮৫ (৪.০০ এর মধ্যে)
স্বাক্ষর: পরীক্ষা নিয়ন্ত্রক ও উপাচার্য
তারিখ: ১৫ জানুয়ারি ২০২৪
    """.trimIndent()

    private val sampleContractText = """
বাণিজ্যিক চুক্তিপত্র / COMMERCIAL CONTRACT
স্মারক নং: বব/২০২৪/৭৮৯

প্রথম পক্ষ: বাংলিভো টেকনোলজিস লিমিটেড
দ্বিতীয় পক্ষ: মেট্রো ডিস্ট্রিবিউশন বাংলাদেশ
বিষয়: সফ্টওয়্যার লাইসেন্স এবং আইটি সেবা প্রদান চুক্তি
মেয়াদ: ১লা জানুয়ারি ২০২৪ হইতে ৩১শে ডিসেম্বর ২০২৬ পর্যন্ত।
শর্তাবলী: উভয় পক্ষ সম্মত হইয়া অত্র দলিলে স্বাক্ষর করিলেন।
    """.trimIndent()

    private val initialDocs = listOf(
        ScannedDocument(
            id = "doc-1",
            title = "Bangla Smart NID Card",
            category = DocumentCategory.ID_CARD,
            createdAt = System.currentTimeMillis() - 3600000 * 2,
            pages = listOf(
                ScannedPage(
                    id = "page-1-1",
                    pageNumber = 1,
                    imageResId = R.drawable.sample_id_card,
                    enhanceMode = EnhanceMode.MAGIC_COLOR,
                    extractedBanglaText = sampleBanglaText
                ),
                ScannedPage(
                    id = "page-1-2",
                    pageNumber = 2,
                    imageResId = R.drawable.sample_id_card,
                    enhanceMode = EnhanceMode.MAGIC_COLOR,
                    extractedBanglaText = "Emergency Contact: 01711-000000\nBlood Group: B+\nIssued by: Bangladesh Election Commission"
                )
            ),
            fileSizeFormatted = "2.1 MB",
            isSynced = true,
            isFavorite = true,
            folder = "ID Cards & Passports"
        ),
        ScannedDocument(
            id = "doc-2",
            title = "Dhaka University Certificate",
            category = DocumentCategory.BANGLA_OCR,
            createdAt = System.currentTimeMillis() - 3600000 * 24,
            pages = listOf(
                ScannedPage(
                    id = "page-2-1",
                    pageNumber = 1,
                    imageResId = R.drawable.sample_bangla_doc,
                    enhanceMode = EnhanceMode.MAGIC_COLOR,
                    extractedBanglaText = sampleAcademicCertText
                )
            ),
            fileSizeFormatted = "1.8 MB",
            isSynced = true,
            isFavorite = true,
            folder = "Education"
        ),
        ScannedDocument(
            id = "doc-3",
            title = "Banglivo Commercial Contract 2026",
            category = DocumentCategory.PDF,
            createdAt = System.currentTimeMillis() - 3600000 * 48,
            pages = listOf(
                ScannedPage(
                    id = "page-3-1",
                    pageNumber = 1,
                    imageResId = R.drawable.sample_bangla_doc,
                    enhanceMode = EnhanceMode.BLACK_WHITE,
                    extractedBanglaText = sampleContractText
                )
            ),
            fileSizeFormatted = "3.4 MB",
            isSynced = true,
            isFavorite = false,
            folder = "Work Documents"
        ),
        ScannedDocument(
            id = "doc-4",
            title = "Bengali Literature Notes (Rabindranath)",
            category = DocumentCategory.BOOK,
            createdAt = System.currentTimeMillis() - 3600000 * 72,
            pages = listOf(
                ScannedPage(
                    id = "page-4-1",
                    pageNumber = 1,
                    imageResId = R.drawable.sample_bangla_doc,
                    enhanceMode = EnhanceMode.GRAYSCALE,
                    extractedBanglaText = "গীতাঞ্জলি - রবীন্দ্রনাথ ঠাকুর\nআমার সোনার বাংলা, আমি তোমায় ভালোবাসি। চিরদিন তোমার আকাশ, তোমার বাতাস, আমার প্রাণে বাজায় বাঁশি।"
                )
            ),
            fileSizeFormatted = "4.2 MB",
            isSynced = false,
            isFavorite = false,
            folder = "Education"
        )
    )

    private val _documents = MutableStateFlow<List<ScannedDocument>>(initialDocs)
    val documents: StateFlow<List<ScannedDocument>> = _documents.asStateFlow()

    private val _settings = MutableStateFlow(ScannerSettings())
    val settings: StateFlow<ScannerSettings> = _settings.asStateFlow()

    fun addDocument(document: ScannedDocument) {
        _documents.update { listOf(document) + it }
    }

    fun updateDocument(document: ScannedDocument) {
        _documents.update { list ->
            list.map { if (it.id == document.id) document else it }
        }
    }

    fun deleteDocument(id: String) {
        _documents.update { list -> list.filterNot { it.id == id } }
    }

    fun toggleFavorite(id: String) {
        _documents.update { list ->
            list.map { if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it }
        }
    }

    fun updateSettings(newSettings: ScannerSettings) {
        _settings.value = newSettings
    }

    fun triggerSync() {
        _documents.update { list ->
            list.map { it.copy(isSynced = true) }
        }
    }

    fun clearCache(): String {
        return "142 MB cached files successfully cleared."
    }
}
