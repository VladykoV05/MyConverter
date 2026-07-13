package com.vladykoivan.myconverter.util

import com.vladykoivan.myconverter.data.BankBranch

object RateFilter {

    fun getClientRate(branch: BankBranch, currency: String, clientWantsToBuy: Boolean): Double? {
        return if (clientWantsToBuy) {
            branch.getRate(currency, isBankBuying = false)
        } else {
            branch.getRate(currency, isBankBuying = true)
        }
    }

    fun getTop10BestRates(
        branches: List<BankBranch>,
        currency: String,
        clientWantsToBuy: Boolean
    ): List<BankBranch> {
        val branchesWithRate = branches.filter { branch ->
            getClientRate(branch, currency, clientWantsToBuy) != null
        }

        return if (clientWantsToBuy) {
            branchesWithRate
                .sortedBy { getClientRate(it, currency, true) ?: Double.MAX_VALUE }
                .take(10)
        } else {
            branchesWithRate
                .sortedByDescending { getClientRate(it, currency, false) ?: 0.0 }
                .take(10)
        }
    }

    fun filterBranches(
        branches: List<BankBranch>,
        searchQuery: String,
        settlementType: String?,
        city: String?,
        favoritesOnly: Boolean,
        showBestRates: Boolean,
        bestRateCurrency: String,
        clientWantsToBuy: Boolean
    ): List<BankBranch> {
        var filtered = branches

        if (searchQuery.isNotEmpty()) {
            val query = searchQuery.lowercase()
            filtered = filtered.filter { branch ->
                branch.branchName.lowercase().contains(query) ||
                        branch.settlementName.lowercase().contains(query) ||
                        branch.street.lowercase().contains(query) ||
                        branch.getAddress().lowercase().contains(query)
            }
        }

        settlementType?.let { type ->
            filtered = filtered.filter { it.getSettlementType() == type }
        }

        city?.let { name ->
            filtered = filtered.filter { it.settlementName == name }
        }

        if (favoritesOnly) {
            filtered = filtered.filter { it.isFavorite }
        }

        if (showBestRates) {
            filtered = getTop10BestRates(filtered, bestRateCurrency, clientWantsToBuy)
        }

        return filtered
    }

    fun calculateExchange(
        amount: Double,
        rate: Double,
        clientWantsToBuy: Boolean
    ): Double {
        return if (clientWantsToBuy) amount / rate else amount * rate
    }
}
