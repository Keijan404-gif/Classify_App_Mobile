package com.example

import com.example.data.FinanceTxEntity
import com.example.data.SavingsGoalEntity
import com.example.data.StudentPreferences
import com.example.ui.StudentUiState
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun financeBalances_areSeparatedByCategory() {
    val state = StudentUiState(
      prefs = StudentPreferences(classCashTotal = 45_000L),
      transactions = listOf(
        FinanceTxEntity(id = 1L, title = "Uang Saku", amount = 150_000L, isIncome = true, category = "Uang Jajan", dateKey = "2026-12-09"),
        FinanceTxEntity(id = 2L, title = "Kantin", amount = 20_000L, isIncome = false, category = "Kantin", dateKey = "2026-12-09"),
        FinanceTxEntity(id = 3L, title = "Bayar Kas", amount = 10_000L, isIncome = false, category = "Uang Kas", dateKey = "2026-12-09"),
        FinanceTxEntity(id = 4L, title = "Tabungan: Sepatu", amount = 50_000L, isIncome = false, category = "Tabungan", dateKey = "2026-12-09"),
      ),
      savingsGoals = listOf(
        SavingsGoalEntity(id = 1L, title = "Sepatu", targetAmount = 350_000L, savedAmount = 210_000L),
        SavingsGoalEntity(id = 2L, title = "Buku", targetAmount = 150_000L, savedAmount = 95_000L),
      ),
    )

    assertEquals(150_000L, state.allowanceIncome)
    assertEquals(20_000L, state.allowanceExpense)
    assertEquals(130_000L, state.allowanceBalance)
    assertEquals(2, state.allowanceTransactions.size)

    assertEquals(10_000L, state.studentCashPaidTotal)
    assertEquals(45_000L, state.classCashBalance)
    assertEquals(1, state.classCashTransactions.size)

    assertEquals(305_000L, state.savingsBalance)
    assertEquals(500_000L, state.savingsTargetTotal)
    assertEquals(195_000L, state.savingsRemainingTotal)
  }
}
