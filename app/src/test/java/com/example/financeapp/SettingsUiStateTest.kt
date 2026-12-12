package com.example.financeapp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsUiStateTest {

    @Test
    fun balanceIsVisibleWhenNavigationStarts() {
        assertTrue(SettingsUiState().showBalance)
    }

    @Test
    fun hidingBalanceIsKeptUntilItIsShownAgain() {
        val hidden = SettingsUiState().withShowBalance(false)
        assertFalse(hidden.showBalance)
        assertTrue(hidden.withShowBalance(true).showBalance)
    }
}
