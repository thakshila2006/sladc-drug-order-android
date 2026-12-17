package lk.sladc.drugorder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import lk.sladc.drugorder.data.local.AppDatabase
import lk.sladc.drugorder.data.repository.DrugOrderViewModel
import lk.sladc.drugorder.ui.screens.DrugOrderScreen
import lk.sladc.drugorder.ui.screens.SavedOrdersScreen

private enum class AppRoute {
    ORDER_FORM,
    SAVED_ORDERS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val appContext = context.applicationContext
            val db = remember { AppDatabase.getInstance(appContext) }
            val viewModel = remember { DrugOrderViewModel(appContext, db) }
            var route by remember { mutableStateOf(AppRoute.ORDER_FORM) }

            when (route) {
                AppRoute.ORDER_FORM -> {
                    DrugOrderScreen(
                        viewModel = viewModel,
                        onOpenSavedOrders = { route = AppRoute.SAVED_ORDERS }
                    )
                }
                AppRoute.SAVED_ORDERS -> {
                    SavedOrdersScreen(
                        ordersFlow = db.drugOrderDao().observeOrders(),
                        onBack = { route = AppRoute.ORDER_FORM }
                    )
                }
            }
        }
    }
}