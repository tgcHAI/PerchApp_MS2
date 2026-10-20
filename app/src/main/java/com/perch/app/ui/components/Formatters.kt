package com.perch.app.ui.components

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val fullFormat = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH)
private val shortFormat = DateTimeFormatter.ofPattern("MMM dd", Locale.ENGLISH)

/** "Sep 15, 2026" */
fun LocalDate.full(): String = format(fullFormat)

/** "SEP 15" */
fun LocalDate.short(): String = format(shortFormat).uppercase(Locale.ENGLISH)
