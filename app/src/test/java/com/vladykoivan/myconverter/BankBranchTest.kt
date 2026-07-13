package com.vladykoivan.myconverter

import com.vladykoivan.myconverter.data.BankBranch
import com.vladykoivan.myconverter.util.RateFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BankBranchTest {

    private fun createBranch(
        usdBuy: String? = "3.10",
        usdSell: String? = "3.20",
        eurBuy: String? = null,
        eurSell: String? = null
    ) = BankBranch(
        id = "1",
        branchName = "Отделение 100",
        settlementName = "Минск",
        type = "г.",
        street = "Ленина",
        homeNumber = "1",
        usdBuy = usdBuy,
        usdSell = usdSell,
        eurBuy = eurBuy,
        eurSell = eurSell,
        rubBuy = null, rubSell = null,
        gbpBuy = null, gbpSell = null,
        cadBuy = null, cadSell = null,
        plnBuy = null, plnSell = null,
        sekBuy = null, sekSell = null,
        chfBuy = null, chfSell = null,
        jpyBuy = null, jpySell = null,
        cnyBuy = null, cnySell = null,
        czkBuy = null, czkSell = null,
        nokBuy = null, nokSell = null
    )

    @Test
    fun getRate_parsesCommaDecimal() {
        val branch = createBranch(usdBuy = "3,15")
        assertEquals(3.15, branch.getRate("USD", isBankBuying = true)!!, 0.001)
    }

    @Test
    fun getRate_returnsNullForZero() {
        val branch = createBranch(usdBuy = "0")
        assertNull(branch.getRate("USD", isBankBuying = true))
    }

    @Test
    fun getRate_returnsNullForEmpty() {
        val branch = createBranch(usdBuy = "")
        assertNull(branch.getRate("USD", isBankBuying = true))
    }

    @Test
    fun getSettlementType_mapsKnownType() {
        val branch = createBranch()
        assertEquals("Город", branch.getSettlementType())
    }

    @Test
    fun getAddress_formatsCorrectly() {
        val branch = createBranch()
        assertEquals("Минск, Ленина, 1", branch.getAddress())
    }

    @Test
    fun getAvailableCurrencies_returnsOnlyWithRates() {
        val branch = createBranch()
        assertEquals(listOf("USD"), branch.getAvailableCurrencies())
    }
}
