package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditDao {
    @Query("SELECT * FROM audits ORDER BY createdAt DESC")
    fun getAllAudits(): Flow<List<AuditEntity>>

    @Query("SELECT * FROM audits WHERE id = :id")
    suspend fun getAuditById(id: String): AuditEntity?

    @Query("SELECT * FROM audits WHERE id = :id")
    fun observeAuditById(id: String): Flow<AuditEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudit(audit: AuditEntity)

    @Update
    suspend fun updateAudit(audit: AuditEntity)

    @Query("DELETE FROM audits WHERE id = :id")
    suspend fun deleteAuditById(id: String)

    @Query("DELETE FROM audits")
    suspend fun deleteAllAudits()
}

@Dao
interface TemplateDao {
    @Query("SELECT * FROM templates ORDER BY createdAt DESC")
    fun getAllTemplates(): Flow<List<TemplateEntity>>

    @Query("SELECT * FROM templates WHERE id = :id")
    suspend fun getTemplateById(id: String): TemplateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: TemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplates(templates: List<TemplateEntity>)

    @Query("DELETE FROM templates WHERE id = :id")
    suspend fun deleteTemplateById(id: String)

    @Query("DELETE FROM templates")
    suspend fun deleteAllTemplates()
}

@Dao
interface FindingDao {
    @Query("SELECT * FROM findings ORDER BY createdAt DESC")
    fun getAllFindings(): Flow<List<FindingEntity>>

    @Query("SELECT * FROM findings WHERE sourceAuditId = :auditId")
    fun getFindingsByAuditId(auditId: String): Flow<List<FindingEntity>>

    @Query("SELECT * FROM findings WHERE id = :id")
    suspend fun getFindingById(id: String): FindingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinding(finding: FindingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFindings(findings: List<FindingEntity>)

    @Query("DELETE FROM findings WHERE sourceAuditId = :auditId")
    suspend fun deleteFindingsByAuditId(auditId: String)

    @Query("DELETE FROM findings WHERE id = :id")
    suspend fun deleteFindingById(id: String)

    @Query("DELETE FROM findings")
    suspend fun deleteAllFindings()
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM auditor_profile WHERE id = 1")
    fun getProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM auditor_profile WHERE id = 1")
    suspend fun getProfileSync(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: ProfileEntity)
}

@Dao
interface BrandingDao {
    @Query("SELECT * FROM report_branding WHERE id = 1")
    fun getBranding(): Flow<BrandingEntity?>

    @Query("SELECT * FROM report_branding WHERE id = 1")
    suspend fun getBrandingSync(): BrandingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBranding(branding: BrandingEntity)
}
