package com.farhad.expensetracker.android.ui

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val moneyFormat = DecimalFormat("#,##0.00")
private val dayFormat = DateTimeFormatter.ofPattern("dd MMM yyyy")
private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy")

fun BigDecimal.asMoney(): String = "Rs " + moneyFormat.format(setScale(2, RoundingMode.HALF_UP))
fun LocalDate.asDay(): String = format(dayFormat)
fun YearMonth.asTitle(): String = format(monthFormat)
