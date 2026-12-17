package lk.sladc.drugorder.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.Flow
import lk.sladc.drugorder.data.local.OrderDetailRow
import lk.sladc.drugorder.data.local.OrderEntity
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    order: OrderEntity,
    itemsFlow: Flow<List<OrderDetailRow>>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val rows by itemsFlow.collectAsState(initial = emptyList())

    fun buildSummaryText(): String {
        val sb = StringBuilder()
        sb.appendLine("SLADC ඖෂධ ඇණවුම: ${order.orderCode}")
        sb.appendLine("දිනය: ${order.orderDate}")
        sb.appendLine("----------------------------------------")
        rows.forEachIndexed { index, r ->
            sb.appendLine("${index + 1}. ${r.nameSi} (${r.packSize})")
            sb.appendLine("   ප්‍රමාණය: ${r.quantity} x රු. ${String.format(Locale.US, "%,.2f", r.unitPrice)} = රු. ${String.format(Locale.US, "%,.2f", r.lineTotal)}")
        }
        sb.appendLine("----------------------------------------")
        sb.appendLine("මුළු ඒකක: ${order.totalItems}")
        sb.appendLine("මුළු වටිනාකම: රු. ${String.format(Locale.US, "%,.2f", order.totalAmount)}")
        return sb.toString()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = order.orderCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text(
                            text = "←",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E4631),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                color = Color(0xFFEAF4EE),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "මුළු ඒකක: ${order.totalItems}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF1E4631)
                        )
                        Text(
                            text = "මුළු වටිනාකම: රු. ${String.format(Locale.US, "%,.2f", order.totalAmount)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E4631)
                        )
                    }
                    Button(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "SLADC ඖෂධ ඇණවුම - ${order.orderCode}")
                                putExtra(Intent.EXTRA_TEXT, buildSummaryText())
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "ඇණවුම බෙදාගන්න"))
                        }
                    ) {
                        Text("Share")
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(rows, key = { it.id }) { row ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = row.nameSi,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "ඇසුරුම: ${row.packSize} • ඒකක මිල: රු. ${String.format(Locale.US, "%,.2f", row.unitPrice)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "ප්‍රමාණය: ${row.quantity}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "රු. ${String.format(Locale.US, "%,.2f", row.lineTotal)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E4631)
                            )
                        }
                    }
                }
            }
        }
    }
}