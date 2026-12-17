package lk.sladc.drugorder.ui.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val currencySymbols = DecimalFormatSymbols(Locale.US)
    private val currencyFormatter = ThreadLocal.withInitial {
        DecimalFormat("#,##0.00", currencySymbols)
    }
    private val dateTimeFormatter = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd  hh:mm a", Locale.getDefault())
    }

    fun formatLkr(amount: Double): String {
        val formatter = currencyFormatter.get() ?: DecimalFormat("#,##0.00", currencySymbols)
        return "රු. ${formatter.format(amount)}"
    }

    fun formatDateTime(timestampMillis: Long): String {
        val formatter = dateTimeFormatter.get()
            ?: SimpleDateFormat("yyyy-MM-dd  hh:mm a", Locale.getDefault())
        return formatter.format(Date(timestampMillis))
    }
}
