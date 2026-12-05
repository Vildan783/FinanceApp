package com.example.financeapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.financeapp.legacy.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MviPracticeTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun incomeAndExpenseAreSavedToRoom() {
        val incomeDescription = "Стипендия ${System.currentTimeMillis()}"

        openEditor()
        composeTestRule.onNodeWithText(string(R.string.editor_income)).performClick()
        enterAmount("1000")
        enterDescription(incomeDescription)
        composeTestRule.onNodeWithText(string(R.string.editor_save)).performClick()

        val income = composeTestRule.activity.getString(
            R.string.transaction_history_income,
            incomeDescription,
            1000,
        )
        waitForText(income)
        composeTestRule.onNodeWithText(income).assertIsDisplayed()

        openEditor()
        composeTestRule.onNodeWithText(string(R.string.editor_expense)).performClick()
        val expenseDescription = "Обед ${System.currentTimeMillis()}"
        enterAmount("0")
        enterDescription(expenseDescription)
        composeTestRule.onNodeWithText(string(R.string.editor_save)).performClick()
        waitForText(string(R.string.editor_amount_error))

        clearAmount()
        enterAmount("250")
        composeTestRule.onNodeWithText(string(R.string.editor_save)).performClick()

        val expense = composeTestRule.activity.getString(
            R.string.transaction_history_expense,
            expenseDescription,
            250,
        )
        waitForText(expense)
        composeTestRule.onNodeWithText(expense).assertIsDisplayed()
    }

    private fun openEditor() {
        val add = string(R.string.history_add)
        waitForText(add)
        composeTestRule.onNodeWithText(add).performClick()
        waitForText(string(R.string.editor_title))
    }

    private fun enterAmount(value: String) {
        composeTestRule.onAllNodes(hasSetTextAction())[0].performTextInput(value)
    }

    private fun clearAmount() {
        composeTestRule.onAllNodes(hasSetTextAction())[0].performTextClearance()
    }

    private fun enterDescription(value: String) {
        composeTestRule.onAllNodes(hasSetTextAction())[1].performTextInput(value)
    }

    private fun string(id: Int): String = composeTestRule.activity.getString(id)

    private fun waitForText(text: String) {
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText(text)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
