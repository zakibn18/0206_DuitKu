package com.example.duitku.viewmodel

internal fun Double.toMoneyInput(): String = toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ',')
