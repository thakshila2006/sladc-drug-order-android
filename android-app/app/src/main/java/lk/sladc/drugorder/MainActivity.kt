package lk.sladc.drugorder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import lk.sladc.drugorder.data.repository.DrugOrderViewModel
import lk.sladc.drugorder.ui.screens.DrugOrderScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val viewModel = remember { DrugOrderViewModel(context.applicationContext) }
            DrugOrderScreen(viewModel = viewModel)
        }
    }
}