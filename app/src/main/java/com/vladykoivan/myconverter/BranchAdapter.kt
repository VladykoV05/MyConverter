package com.vladykoivan.myconverter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vladykoivan.myconverter.data.BankBranch
import com.vladykoivan.myconverter.databinding.ItemBranchBinding
import com.vladykoivan.myconverter.util.RateFilter

class BranchAdapter(
    private val onBranchClick: (BankBranch) -> Unit,
    private val onFavoriteToggle: (BankBranch, Boolean) -> Unit
) : ListAdapter<BranchAdapter.BranchItem, BranchAdapter.ViewHolder>(DIFF_CALLBACK) {

    data class BranchItem(
        val branch: BankBranch,
        val showRate: Boolean = false,
        val rateCurrency: String? = null,
        val clientWantsToBuy: Boolean = true
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBranchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun submitBranches(
        branches: List<BankBranch>,
        showRate: Boolean = false,
        rateCurrency: String? = null,
        clientWantsToBuy: Boolean = true
    ) {
        submitList(branches.map {
            BranchItem(it, showRate, rateCurrency, clientWantsToBuy)
        })
    }

    inner class ViewHolder(private val binding: ItemBranchBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: BranchItem) {
            val branch = item.branch
            binding.branchName.text = branch.branchName
            binding.branchAddress.text = branch.getAddress()
            binding.branchType.text = branch.getSettlementType()

            if (item.showRate && item.rateCurrency != null) {
                val rate = RateFilter.getClientRate(branch, item.rateCurrency, item.clientWantsToBuy)
                if (rate != null) {
                    binding.rateInfo.visibility = View.VISIBLE
                    binding.rateInfo.text = binding.root.context.getString(
                        R.string.rate_info_format,
                        item.rateCurrency,
                        rate
                    )
                } else {
                    binding.rateInfo.visibility = View.GONE
                }
            } else {
                binding.rateInfo.visibility = View.GONE
            }

            binding.favoriteCheckbox.setOnCheckedChangeListener(null)
            binding.favoriteCheckbox.isChecked = branch.isFavorite
            binding.favoriteCheckbox.tag = branch.id

            binding.root.setOnClickListener { onBranchClick(branch) }

            binding.favoriteCheckbox.setOnCheckedChangeListener { checkBox, isChecked ->
                if (checkBox.tag == branch.id && branch.isFavorite != isChecked) {
                    onFavoriteToggle(branch, isChecked)
                }
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<BranchItem>() {
            override fun areItemsTheSame(oldItem: BranchItem, newItem: BranchItem) =
                oldItem.branch.id == newItem.branch.id

            override fun areContentsTheSame(oldItem: BranchItem, newItem: BranchItem) =
                oldItem == newItem
        }
    }
}
