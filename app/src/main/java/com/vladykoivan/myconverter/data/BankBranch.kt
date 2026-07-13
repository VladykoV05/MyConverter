package com.vladykoivan.myconverter.data

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "bank_branches")
data class BankBranch(
    @PrimaryKey
    @SerializedName("filial_id")
    val id: String,

    @SerializedName("filials_text")
    val branchName: String,

    @SerializedName("name")
    val settlementName: String,

    @SerializedName("name_type")
    val type: String,

    val street: String,

    @SerializedName("home_number")
    val homeNumber: String,

    @SerializedName("USD_in") val usdBuy: String?,
    @SerializedName("USD_out") val usdSell: String?,
    @SerializedName("EUR_in") val eurBuy: String?,
    @SerializedName("EUR_out") val eurSell: String?,
    @SerializedName("RUB_in") val rubBuy: String?,
    @SerializedName("RUB_out") val rubSell: String?,
    @SerializedName("GBP_in") val gbpBuy: String?,
    @SerializedName("GBP_out") val gbpSell: String?,
    @SerializedName("CAD_in") val cadBuy: String?,
    @SerializedName("CAD_out") val cadSell: String?,
    @SerializedName("PLN_in") val plnBuy: String?,
    @SerializedName("PLN_out") val plnSell: String?,
    @SerializedName("SEK_in") val sekBuy: String?,
    @SerializedName("SEK_out") val sekSell: String?,
    @SerializedName("CHF_in") val chfBuy: String?,
    @SerializedName("CHF_out") val chfSell: String?,
    @SerializedName("JPY_in") val jpyBuy: String?,
    @SerializedName("JPY_out") val jpySell: String?,
    @SerializedName("CNY_in") val cnyBuy: String?,
    @SerializedName("CNY_out") val cnySell: String?,
    @SerializedName("CZK_in") val czkBuy: String?,
    @SerializedName("CZK_out") val czkSell: String?,
    @SerializedName("NOK_in") val nokBuy: String?,
    @SerializedName("NOK_out") val nokSell: String?,

    var isFavorite: Boolean = false
) : Parcelable {

    companion object {
        val ALL_CURRENCIES = listOf(
            "USD", "EUR", "RUB", "GBP", "CAD", "PLN", "SEK",
            "CHF", "JPY", "CNY", "CZK", "NOK"
        )

        private val SETTLEMENT_TYPE_MAP = mapOf(
            "г." to "Город",
            "д." to "Деревня",
            "агрогородок" to "Агрогородок",
            "п." to "Посёлок",
            "ПТО" to "Пункт таможенного оформления",
            "п.п." to "Пункт пропуска",
            "к.п." to "Курортный посёлок",
            "г.п." to "Городской посёлок",
            "" to "Остальные типы"
        )
    }

    fun getAddress(): String = "$settlementName, $street, $homeNumber"

    fun getSettlementType(): String = SETTLEMENT_TYPE_MAP[type] ?: type

    fun hasCurrency(currency: String): Boolean {
        return getRate(currency, isBankBuying = true) != null ||
                getRate(currency, isBankBuying = false) != null
    }

    /**
     * @param isBankBuying true = банк покупает валюту у клиента (USD_in),
     *                     false = банк продаёт валюту клиенту (USD_out)
     */
    fun getRate(currency: String, isBankBuying: Boolean): Double? {
        return parseRateString(getRateString(currency, isBankBuying))
    }

    private fun getRateString(currency: String, isBankBuying: Boolean): String? {
        return when (currency) {
            "USD" -> if (isBankBuying) usdBuy else usdSell
            "EUR" -> if (isBankBuying) eurBuy else eurSell
            "RUB" -> if (isBankBuying) rubBuy else rubSell
            "GBP" -> if (isBankBuying) gbpBuy else gbpSell
            "CAD" -> if (isBankBuying) cadBuy else cadSell
            "PLN" -> if (isBankBuying) plnBuy else plnSell
            "SEK" -> if (isBankBuying) sekBuy else sekSell
            "CHF" -> if (isBankBuying) chfBuy else chfSell
            "JPY" -> if (isBankBuying) jpyBuy else jpySell
            "CNY" -> if (isBankBuying) cnyBuy else cnySell
            "CZK" -> if (isBankBuying) czkBuy else czkSell
            "NOK" -> if (isBankBuying) nokBuy else nokSell
            else -> null
        }
    }

    private fun parseRateString(rateStr: String?): Double? {
        if (rateStr.isNullOrBlank()) return null
        val clean = rateStr.trim()
        if (clean.isEmpty() || clean == "0" || clean == "0.0" || clean == "0,0") return null
        return clean.replace(",", ".").toDoubleOrNull()?.takeIf { it > 0 }
    }

    fun getAvailableCurrencies(): List<String> = ALL_CURRENCIES.filter { hasCurrency(it) }
}
