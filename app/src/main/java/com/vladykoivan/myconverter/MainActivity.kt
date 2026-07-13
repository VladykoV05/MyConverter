package com.vladykoivan.myconverter

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.vladykoivan.myconverter.data.BankBranch
import com.vladykoivan.myconverter.databinding.ActivityMainBinding
import com.vladykoivan.myconverter.ui.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: BranchAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupCurrencySpinner()
        setupSearch()
        setupButtons()
        setupFilterButtons()
        setupSwipeRefresh()
        observeUiState()
    }

    private fun setupRecyclerView() {
        adapter = BranchAdapter(
            onBranchClick = { branch -> openBranchDetails(branch) },
            onFavoriteToggle = { branch, isChecked -> viewModel.toggleFavorite(branch, isChecked) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupCurrencySpinner() {
        val currencyAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            BankBranch.ALL_CURRENCIES
        )
        currencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.currencySpinner.adapter = currencyAdapter
        binding.currencySpinner.setSelection(0)
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.setSearchQuery(s.toString().trim())
            }
        })
    }

    private fun setupButtons() {
        binding.findBestRatesButton.setOnClickListener {
            val clientWantsToBuy = binding.operationRadioGroup.checkedRadioButtonId == R.id.radioBuy
            viewModel.findBestRates(clientWantsToBuy)
        }

        binding.resetFiltersButton.setOnClickListener {
            viewModel.resetFilters()
            binding.searchEditText.text.clear()
            binding.switchFavorites.isChecked = false
            binding.operationRadioGroup.check(R.id.radioBuy)
            binding.currencySpinner.setSelection(0)
            binding.filterTypes.text = getString(R.string.all_types)
            binding.filterCities.text = getString(R.string.all_cities)
            binding.findBestRatesButton.text = getString(R.string.find_best_rates)
            binding.findBestRatesButton.backgroundTintList =
                ContextCompat.getColorStateList(this, R.color.primary_green)
        }
    }

    private fun setupFilterButtons() {
        binding.filterTypes.setOnClickListener { showSettlementTypeFilterDialog() }
        binding.filterCities.setOnClickListener { showCityFilterDialog() }
        binding.switchFavorites.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setFavoritesOnly(isChecked)
        }
        binding.retryButton.setOnClickListener { viewModel.loadBranches() }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener { viewModel.loadBranches() }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitBranches(
                        branches = state.filteredBranches,
                        showRate = state.isShowingBestRates,
                        rateCurrency = if (state.isShowingBestRates) state.bestRateCurrency else null,
                        clientWantsToBuy = state.clientWantsToBuy
                    )

                    binding.swipeRefresh.isRefreshing = state.isLoading

                    binding.statusText.text = state.statusMessage
                    binding.statusText.visibility = View.VISIBLE

                    val isEmpty = state.filteredBranches.isEmpty() && !state.isLoading
                    binding.emptyStateLayout.visibility = if (isEmpty) View.VISIBLE else View.GONE
                    binding.recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE

                    binding.filterTypes.text = state.selectedSettlementType ?: getString(R.string.all_types)
                    binding.filterCities.text = state.selectedCity ?: getString(R.string.all_cities)

                    if (state.bestRatesButtonActive) {
                        val operation = if (state.clientWantsToBuy) {
                            getString(R.string.operation_buying)
                        } else {
                            getString(R.string.operation_selling)
                        }
                        binding.findBestRatesButton.text = getString(
                            R.string.status_best_rates_found,
                            operation,
                            state.bestRateCurrency
                        )
                        binding.findBestRatesButton.backgroundTintList =
                            ContextCompat.getColorStateList(this@MainActivity, R.color.primary_green_light)
                    }
                }
            }
        }

        binding.currencySpinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    viewModel.setBestRateCurrency(BankBranch.ALL_CURRENCIES[position])
                }

                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }
    }

    private fun openBranchDetails(branch: BankBranch) {
        val intent = Intent(this, BranchDetailsActivity::class.java)
        intent.putExtra(BranchDetailsActivity.EXTRA_BRANCH, branch)
        startActivity(intent)
    }

    private fun showSettlementTypeFilterDialog() {
        val types = mutableListOf(getString(R.string.all_types))
        types.addAll(viewModel.getSettlementTypes())

        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_select_settlement_type)
            .setItems(types.toTypedArray()) { _, which ->
                val selected = if (which == 0) null else types[which]
                viewModel.setSettlementType(selected)
                binding.filterCities.text = getString(R.string.all_cities)
            }
            .show()
    }

    private fun showCityFilterDialog() {
        val cities = mutableListOf(getString(R.string.all_cities))
        cities.addAll(viewModel.getCities())

        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_select_city)
            .setItems(cities.toTypedArray()) { _, which ->
                val selected = if (which == 0) null else cities[which]
                viewModel.setCity(selected)
            }
            .show()
    }
}
