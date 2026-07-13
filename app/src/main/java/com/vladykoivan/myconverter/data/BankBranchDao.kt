package com.vladykoivan.myconverter.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BankBranchDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(branches: List<BankBranch>)

    @Query("DELETE FROM bank_branches")
    suspend fun deleteAll()

    @Query("SELECT * FROM bank_branches")
    suspend fun getAllBranches(): List<BankBranch>

    @Query("SELECT * FROM bank_branches WHERE isFavorite = 1")
    fun getFavoriteBranches(): Flow<List<BankBranch>>

    @Query("UPDATE bank_branches SET isFavorite = :isFavorite WHERE id = :branchId")
    suspend fun updateFavoriteStatus(branchId: String, isFavorite: Boolean)
}
