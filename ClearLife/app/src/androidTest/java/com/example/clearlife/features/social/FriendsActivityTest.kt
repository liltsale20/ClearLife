package com.example.clearlife.features.social

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FriendsActivityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<FriendsActivity>()


    @Test
    fun cambioSezione_mostraClassifiche() {

        composeTestRule.onNodeWithText("Classifiche")
            .performClick()

        composeTestRule.onNodeWithText("ALCOL", substring = true)
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Classifica basata sui giorni di astinenza")
            .assertIsDisplayed()
    }

    @Test
    fun verificaListaAmiciPresente() {

        composeTestRule.onNodeWithText("I tuoi amici")
            .assertIsDisplayed()
    }
}