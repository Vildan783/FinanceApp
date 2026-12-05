package com.example.financeapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.financeapp.legacy.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Practice04And07Test {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun reducerScreenAndTransactionScreenWork() {
        openPractice(R.string.practice04_short, R.string.practice04_title)
        composeTestRule.onNodeWithText(string(R.string.add_income_button)).performClick()
        composeTestRule.onNodeWithText(string(R.string.add_expense_button)).performClick()
        composeTestRule.onNodeWithText("25250", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.practice_back)).performClick()

        openPractice(R.string.practice07_short, R.string.practice07_title)
        composeTestRule.onAllNodes(hasSetTextAction())[0].performTextInput("Coffee")
        composeTestRule.onAllNodes(hasSetTextAction())[1].performTextInput("250")
        composeTestRule.onNodeWithText(string(R.string.transaction_add)).performClick()

        val expense = composeTestRule.activity.getString(
            R.string.transaction_history_expense,
            "Coffee",
            250,
        )
        waitForText(expense)
        composeTestRule.onNodeWithText(expense).performScrollTo().assertIsDisplayed()
    }

    private fun openPractice(button: Int, title: Int) {
        val label = string(button)
        waitForText(label)
        composeTestRule.onNodeWithText(label).performClick()
        waitForText(string(title))
    }

    private fun string(id: Int): String = composeTestRule.activity.getString(id)

    private fun waitForText(text: String) {
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText(text)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
