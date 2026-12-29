package com.example.duitku.modeldata

data class ReportFile(val name: String, val modifiedAt: Long, val sizeBytes: Long)
data class ReportRow(val date: String, val type: String, val category: String, val wallet: String, val amount: String, val note: String)
