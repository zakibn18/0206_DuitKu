package com.example.duitku.modeldata

import com.google.gson.annotations.SerializedName

data class WalletDto(val id: String, val name: String, val type: String, val balance: Double)
data class WalletListData(val wallets: List<WalletDto>, @SerializedName("total_balance") val totalBalance: Double)
data class WalletSingleData(val wallet: WalletDto)
data class WalletRequest(val name: String, val type: String, val balance: Double)
