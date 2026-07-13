package com.vladykoivan.myconverter

import com.vladykoivan.myconverter.data.BankBranch
import com.vladykoivan.myconverter.util.RateFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class RateFilterTest {

    private fun branch(id: String, usdBuy: String, usdSell: String) = BankBranch(
        id = id,
        branchName = "Branch $id",
        settlementName = "City",
        type = "г.",
        street = "St",
        homeNumber = "1",
        usdBuy = usdBuy,
        usdSell = usdSell,
        eurBuy = null, eurSell = null,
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
    fun getClientRate_buyUsesSellRate() {
        val b = branch("1", "3.00", "3.20")
        assertEquals(3.20, RateFilter.getClientRate(b, "USD", clientWantsToBuy = true)!!, 0.001)
    }

    @Test
    fun getClientRate_sellUsesBuyRate() {
        val b = branch("1", "3.00", "3.20")
        assertEquals(3.00, RateFilter.getClientRate(b, "USD", clientWantsToBuy = false)!!, 0.001)
    }

    @Test
    fun getTop10BestRates_buyPicksLowestSellRate() {
        val branches = listOf(
            branch("1", "3.00", "3.30"),
            branch("2", "3.00", "3.10"),
            branch("3", "3.00", "3.20")
        )
        val result = RateFilter.getTop10BestRates(branches, "USD", clientWantsToBuy = true)
        assertEquals("2", result.first().id)
        assertEquals(3, result.size)
    }

    @Test
    fun getTop10BestRates_sellPicksHighestBuyRate() {
        val branches = listOf(
            branch("1", "3.10", "3.30"),
            branch("2", "3.30", "3.50"),
            branch("3", "3.20", "3.40")
        )
        val result = RateFilter.getTop10BestRates(branches, "USD", clientWantsToBuy = false)
        assertEquals("2", result.first().id)
    }

    @Test
    fun calculateExchange_buyConvertsBynToCurrency() {
        val result = RateFilter.calculateExchange(310.0, 3.10, clientWantsToBuy = true)
        assertEquals(100.0, result, 0.01)
    }

    @Test
    fun calculateExchange_sellConvertsCurrencyToByn() {
        val result = RateFilter.calculateExchange(100.0, 3.10, clientWantsToBuy = false)
        assertEquals(310.0, result, 0.01)
    }

    @Test
    fun filterBranches_appliesSearch() {
        val branches = listOf(
            branch("1", "3.00", "3.20").copy(branchName = "Минск Центр"),
            branch("2", "3.00", "3.20").copy(branchName = "Брест Юг")
        )
        val result = RateFilter.filterBranches(
            branches = branches,
            searchQuery = "брест",
            settlementType = null,
            city = null,
            favoritesOnly = false,
            showBestRates = false,
            bestRateCurrency = "USD",
            clientWantsToBuy = true
        )
        assertEquals(1, result.size)
        assertEquals("2", result.first().id)
    }
}
