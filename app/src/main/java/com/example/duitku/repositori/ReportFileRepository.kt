package com.example.duitku.repositori

import com.example.duitku.modeldata.ReportFile
import com.example.duitku.modeldata.ReportRow
import com.example.duitku.modeldata.TransactionDto
import android.content.ContentResolver
import android.net.Uri
import java.io.BufferedReader
import java.io.File

class ReportFileRepository(private val directory: File) {
    fun list(): List<ReportFile> = directory.listFiles { file -> file.isFile && file.name.matches(FILE_NAME) }
        .orEmpty().sortedByDescending { it.name }.map { ReportFile(it.name, it.lastModified(), it.length()) }

    fun write(year: Int, month: Int, transactions: List<TransactionDto>): ReportFile {
        check(directory.exists() || directory.mkdirs())
        val name = "DuitKu_Laporan_${year}_${month.toString().padStart(2, '0')}.csv"
        val file = File(directory, name)
        file.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.appendLine(listOf("Tanggal", "Tipe", "Kategori", "Dompet", "Nominal", "Catatan").joinToString(","))
            transactions.forEach { row ->
                writer.appendLine(listOf(row.transactionDate, row.type, row.categoryName, row.walletName, row.amount.toString(), row.note.orEmpty()).joinToString(",") { escape(it) })
            }
        }
        return ReportFile(file.name, file.lastModified(), file.length())
    }

    fun read(name: String): List<ReportRow> {
        require(name.matches(FILE_NAME))
        val file = File(directory, name)
        require(file.isFile && file.canonicalFile.parentFile == directory.canonicalFile)
        val csv = BufferedReader(file.reader(Charsets.UTF_8)).use { it.readText() }
        return parse(csv).drop(1).filter { it.isNotEmpty() }.map { columns ->
            require(columns.size == 6)
            ReportRow(columns[0], columns[1], columns[2], columns[3], columns[4], columns[5])
        }
    }

    fun copyTo(name: String, resolver: ContentResolver, destination: Uri) {
        require(name.matches(FILE_NAME))
        val source = File(directory, name)
        require(source.isFile && source.canonicalFile.parentFile == directory.canonicalFile)
        val output = resolver.openOutputStream(destination) ?: error("Cannot open destination")
        output.use { target -> source.inputStream().use { it.copyTo(target) } }
    }

    fun delete(name: String) {
        require(name.matches(FILE_NAME))
        val file = File(directory, name)
        require(file.isFile && file.canonicalFile.parentFile == directory.canonicalFile)
        check(file.delete())
    }

    private fun escape(value: String): String = if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"${value.replace("\"", "\"\"")}\"" else value

    private fun parse(csv: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var index = 0
        while (index < csv.length) {
            val char = csv[index]
            when {
                quoted && char == '"' && csv.getOrNull(index + 1) == '"' -> { field.append('"'); index++ }
                char == '"' -> quoted = !quoted
                char == ',' && !quoted -> { row += field.toString(); field.clear() }
                (char == '\n' || char == '\r') && !quoted -> {
                    row += field.toString(); field.clear(); rows += row; row = mutableListOf()
                    if (char == '\r' && csv.getOrNull(index + 1) == '\n') index++
                }
                else -> field.append(char)
            }
            index++
        }
        if (quoted) throw IllegalArgumentException("Invalid CSV")
        if (field.isNotEmpty() || row.isNotEmpty()) { row += field.toString(); rows += row }
        return rows
    }

    companion object {
        private val FILE_NAME = Regex("DuitKu_Laporan_[0-9]{4}_(0[1-9]|1[0-2])\\.csv")
    }
}
