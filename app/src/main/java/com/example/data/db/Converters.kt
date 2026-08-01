package com.example.data.db

import androidx.room.TypeConverter
import com.example.data.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stringListAdapter = moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )

    private val sectionListAdapter = moshi.adapter<List<ChecklistSection>>(
        Types.newParameterizedType(List::class.java, ChecklistSection::class.java)
    )

    private val resultListAdapter = moshi.adapter<List<AuditChecklistResult>>(
        Types.newParameterizedType(List::class.java, AuditChecklistResult::class.java)
    )

    private val docReviewListAdapter = moshi.adapter<List<DocReview>>(
        Types.newParameterizedType(List::class.java, DocReview::class.java)
    )

    @TypeConverter
    fun fromStringList(value: List<String>?): String = stringListAdapter.toJson(value ?: emptyList())

    @TypeConverter
    fun toStringList(value: String?): List<String> = if (value.isNullOrEmpty()) emptyList() else runCatching { stringListAdapter.fromJson(value) }.getOrNull() ?: emptyList()

    @TypeConverter
    fun fromSectionList(value: List<ChecklistSection>?): String = sectionListAdapter.toJson(value ?: emptyList())

    @TypeConverter
    fun toSectionList(value: String?): List<ChecklistSection> = if (value.isNullOrEmpty()) emptyList() else runCatching { sectionListAdapter.fromJson(value) }.getOrNull() ?: emptyList()

    @TypeConverter
    fun fromResultList(value: List<AuditChecklistResult>?): String = resultListAdapter.toJson(value ?: emptyList())

    @TypeConverter
    fun toResultList(value: String?): List<AuditChecklistResult> = if (value.isNullOrEmpty()) emptyList() else runCatching { resultListAdapter.fromJson(value) }.getOrNull() ?: emptyList()

    @TypeConverter
    fun fromDocReviewList(value: List<DocReview>?): String = docReviewListAdapter.toJson(value ?: emptyList())

    @TypeConverter
    fun toDocReviewList(value: String?): List<DocReview> = if (value.isNullOrEmpty()) emptyList() else runCatching { docReviewListAdapter.fromJson(value) }.getOrNull() ?: emptyList()

    @TypeConverter
    fun fromAuditType(value: AuditType?): String = value?.name ?: AuditType.SITE_FIELD.name

    @TypeConverter
    fun toAuditType(value: String?): AuditType = runCatching { AuditType.valueOf(value ?: "") }.getOrDefault(AuditType.SITE_FIELD)

    @TypeConverter
    fun fromAuditStatus(value: AuditStatus?): String = value?.name ?: AuditStatus.PLANNED.name

    @TypeConverter
    fun toAuditStatus(value: String?): AuditStatus = runCatching { AuditStatus.valueOf(value ?: "") }.getOrDefault(AuditStatus.PLANNED)

    @TypeConverter
    fun fromSeverity(value: Severity?): String = value?.name ?: Severity.MINOR_NC.name

    @TypeConverter
    fun toSeverity(value: String?): Severity = runCatching { Severity.valueOf(value ?: "") }.getOrDefault(Severity.MINOR_NC)

    @TypeConverter
    fun fromFindingStatus(value: FindingStatus?): String = value?.name ?: FindingStatus.OPEN.name

    @TypeConverter
    fun toFindingStatus(value: String?): FindingStatus = runCatching { FindingStatus.valueOf(value ?: "") }.getOrDefault(FindingStatus.OPEN)
}
