package com.mediscope.ai.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.DiseaseCategory
import com.mediscope.ai.ui.components.DiseaseCard
import com.mediscope.ai.ui.theme.MediScopeTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DiseaseCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val disease = Disease(
        id = "flu",
        name = "Influenza",
        overview = "A contagious respiratory illness.",
        category = DiseaseCategory.INFECTIOUS,
    )

    @Test
    fun rendersNameAndCategory() {
        composeRule.setContent {
            MediScopeTheme { DiseaseCard(disease = disease, onClick = {}) }
        }
        composeRule.onNodeWithText("Influenza").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Category Infectious").assertIsDisplayed()
    }

    @Test
    fun clickInvokesCallback() {
        var clicked = false
        composeRule.setContent {
            MediScopeTheme { DiseaseCard(disease = disease, onClick = { clicked = true }) }
        }
        composeRule.onNodeWithText("Influenza").performClick()
        assertTrue(clicked)
    }
}
