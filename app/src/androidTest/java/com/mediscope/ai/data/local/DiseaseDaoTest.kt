package com.mediscope.ai.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.mediscope.ai.data.local.entity.DiseaseEntity
import com.mediscope.ai.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DiseaseDaoTest {

    private lateinit var db: MediScopeDatabase

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MediScopeDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun teardown() = db.close()

    private fun entity(id: String, name: String) = DiseaseEntity(
        id = id,
        name = name,
        overview = "overview",
        symptoms = listOf("s1", "s2"),
        causes = emptyList(),
        treatments = emptyList(),
        prevention = emptyList(),
        riskFactors = emptyList(),
        complications = emptyList(),
        medications = emptyList(),
        category = "General",
        cachedAt = 0L,
        isPopular = true,
    )

    @Test
    fun upsertAndReadPopular_roundTripsListColumns() = runTest {
        db.diseaseDao().upsertAll(listOf(entity("flu", "Flu"), entity("asthma", "Asthma")))

        db.diseaseDao().observePopular().test {
            val rows = awaitItem()
            assertEquals(2, rows.size)
            assertEquals(listOf("s1", "s2"), rows.first().symptoms)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun searchByName_matchesPartialQuery() = runTest {
        db.diseaseDao().upsertAll(listOf(entity("flu", "Influenza")))
        val matches = db.diseaseDao().searchByNameOnce("flu")
        assertEquals(1, matches.size)
    }

    @Test
    fun favorites_reflectInsertAndRemove() = runTest {
        val dao = db.favoriteDao()
        assertFalse(dao.isFavorite("flu").first())

        dao.add(FavoriteEntity("flu", 1L))
        assertTrue(dao.isFavorite("flu").first())

        dao.remove("flu")
        assertFalse(dao.isFavorite("flu").first())
    }
}
