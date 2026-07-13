package com.vladykoivan.myconverter.repository

import com.vladykoivan.myconverter.data.BankBranch
import com.vladykoivan.myconverter.data.BankBranchDao
import com.vladykoivan.myconverter.network.BankApi
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class BranchRepository(
    private val dao: BankBranchDao,
    private val api: BankApi
) {

    suspend fun loadBranches(): LoadResult {
        return try {
            val branches = api.getBranches()
            if (branches.isEmpty()) {
                val cached = dao.getAllBranches()
                if (cached.isNotEmpty()) {
                    LoadResult.Offline(cached, isEmptyApi = true)
                } else {
                    LoadResult.Error(LoadError.EMPTY_API)
                }
            } else {
                val favoriteIds = dao.getFavoriteBranches().first().map { it.id }.toSet()
                val merged = branches.map { it.copy(isFavorite = it.id in favoriteIds) }
                dao.deleteAll()
                dao.insertAll(merged)
                LoadResult.Success(merged)
            }
        } catch (e: Exception) {
            val cached = dao.getAllBranches()
            if (cached.isNotEmpty()) {
                LoadResult.Offline(cached, networkError = mapError(e))
            } else {
                LoadResult.Error(mapError(e))
            }
        }
    }

    suspend fun updateFavorite(branchId: String, isFavorite: Boolean) {
        dao.updateFavoriteStatus(branchId, isFavorite)
    }

    private fun mapError(e: Exception): LoadError = when (e) {
        is UnknownHostException -> LoadError.NO_INTERNET
        is SocketTimeoutException -> LoadError.TIMEOUT
        is HttpException -> LoadError.Server(e.code())
        else -> LoadError.Generic(e.message)
    }

    sealed class LoadResult {
        data class Success(val branches: List<BankBranch>) : LoadResult()
        data class Offline(
            val branches: List<BankBranch>,
            val networkError: LoadError? = null,
            val isEmptyApi: Boolean = false
        ) : LoadResult()
        data class Error(val error: LoadError) : LoadResult()
    }

    sealed class LoadError {
        data object NO_INTERNET : LoadError()
        data object TIMEOUT : LoadError()
        data object EMPTY_API : LoadError()
        data class Server(val code: Int) : LoadError()
        data class Generic(val message: String?) : LoadError()
    }
}
