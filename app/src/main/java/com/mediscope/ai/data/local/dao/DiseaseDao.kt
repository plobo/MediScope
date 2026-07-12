package com.mediscope.ai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mediscope.ai.data.local.entity.DiseaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DiseaseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(diseases: List<DiseaseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(disease: DiseaseEntity)

    @Query("SELECT * FROM diseases WHERE isPopular = 1 ORDER BY name ASC")
    fun observePopular(): Flow<List<DiseaseEntity>>

    @Query("SELECT * FROM diseases WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<DiseaseEntity?>

    @Query("SELECT * FROM diseases WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DiseaseEntity?

    @Query("SELECT * FROM diseases WHERE category = :category ORDER BY name ASC")
    fun observeByCategory(category: String): Flow<List<DiseaseEntity>>

    @Query("SELECT * FROM diseases WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchByName(query: String): Flow<List<DiseaseEntity>>

    @Query("SELECT * FROM diseases WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    suspend fun searchByNameOnce(query: String): List<DiseaseEntity>

    @Query("SELECT * FROM diseases WHERE id IN (:ids)")
    fun observeByIds(ids: List<String>): Flow<List<DiseaseEntity>>
}
