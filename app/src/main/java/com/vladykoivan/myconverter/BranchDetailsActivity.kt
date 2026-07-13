package com.vladykoivan.myconverter

import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.vladykoivan.myconverter.data.BankBranch
import com.vladykoivan.myconverter.databinding.ActivityBranchDetailsBinding
import com.vladykoivan.myconverter.databinding.ItemRateBinding
import com.vladykoivan.myconverter.util.RateFilter

class BranchDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBranchDetailsBinding
    private lateinit var branch: BankBranch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBranchDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        branch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_BRANCH, BankBranch::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_BRANCH)
        } ?: run {
            finish()
            return
        }

        setupToolbar()
        setupRates()
        setupConverter()
    }

    private fun setupToolbar() {
        binding.toolbarTitle.text = branch.settlementName
        binding.backBtn.setOnClickListener { finish() }
    }

    private fun setupRates() {
        binding.ratesContainer.removeAllViews()
        val currencies = branch.getAvailableCurrencies()

        if (currencies.isEmpty()) {
            addRateRow(getString(R.string.no_currencies), null, null)
            return
        }

        currencies.forEach { currency ->
            val buyRate = branch.getRate(currency, isBankBuying = true)
            val sellRate = branch.getRate(currency, isBankBuying = false)
            addRateRow(currency, buyRate, sellRate)
        }
    }

    private fun addRateRow(currency: String, buyRate: Double?, sellRate: Double?) {
        val itemBinding = ItemRateBinding.inflate(LayoutInflater.from(this), binding.ratesContainer, false)
        itemBinding.currencyText.text = currency
        itemBinding.buyRate.text = buyRate?.let { "%.4f".format(it) } ?: getString(R.string.rate_dash)
        itemBinding.sellRate.text = sellRate?.let { "%.4f".format(it) } ?: getString(R.string.rate_dash)
        binding.ratesContainer.addView(itemBinding.root)
    }

    private fun setupConverter() {
        val currencies = branch.getAvailableCurrencies()
        if (currencies.isEmpty()) {
            binding.resultText.text = getString(R.string.no_currencies)
            return
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.currencySpinner.adapter = adapter

        fun calculate() {
            val amount = binding.amountInput.text.toString().toDoubleOrNull() ?: 0.0
            val currency = binding.currencySpinner.selectedItem as String
            val clientWantsToBuy = binding.modeSwitch.isChecked

            val rate = RateFilter.getClientRate(branch, currency, clientWantsToBuy) ?: return
            val result = RateFilter.calculateExchange(amount, rate, clientWantsToBuy)
            binding.resultText.text = "%.2f".format(result)
        }

        binding.amountInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { calculate() }
        })

        binding.currencySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                calculate()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.modeSwitch.setOnCheckedChangeListener { _, _ -> calculate() }
        calculate()
    }

    companion object {
        const val EXTRA_BRANCH = "branch"
    }
}
