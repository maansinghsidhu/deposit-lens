package com.northfield.depositlens.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.depositlens.MainActivity
import com.northfield.depositlens.R
import com.northfield.depositlens.data.local.DepositLensDatabase
import com.northfield.depositlens.data.local.toDomain
import com.northfield.depositlens.domain.DepreciationEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DepositWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            runCatching {
                val dao = DepositLensDatabase.getInstance(context).depositLensDao()
                val units = dao.getAllUnitsSnapshot().filter { !it.isArchived }.map { it.toDomain() }
                val rooms = dao.getAllRoomsSnapshot().map { it.toDomain() }
                val pendingRooms = rooms.count { !it.isAudited }
                val topUnit = units.firstOrNull()
                val netRefund = if (topUnit != null) {
                    val unitRooms = rooms.filter { it.unitId == topUnit.id }
                    val summary = DepreciationEngine.computeLedgerSummary(topUnit, unitRooms)
                    DepreciationEngine.formatCents(summary.netRefundCents)
                } else {
                    "$0.00"
                }
                WidgetSummary(
                    activeUnitsCount = units.size,
                    pendingAuditsCount = pendingRooms,
                    netRefundFormatted = netRefund,
                )
            }.getOrDefault(WidgetSummary(0, 0, "$0.00"))
        }

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.surface)
                        .padding(14.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Text(
                        text = context.getString(R.string.widget_title),
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlanceTheme.colors.primary,
                        ),
                    )
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        text = context.getString(R.string.widget_active_units, snapshot.activeUnitsCount),
                        style = TextStyle(
                            fontSize = 13.sp,
                            color = GlanceTheme.colors.onSurface,
                        ),
                    )
                    Text(
                        text = context.getString(R.string.widget_pending_audits, snapshot.pendingAuditsCount),
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = GlanceTheme.colors.onSurfaceVariant,
                        ),
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = context.getString(R.string.widget_net_refund, snapshot.netRefundFormatted),
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = GlanceTheme.colors.secondary,
                        ),
                    )
                }
            }
        }
    }

    private data class WidgetSummary(
        val activeUnitsCount: Int,
        val pendingAuditsCount: Int,
        val netRefundFormatted: String,
    )
}

class DepositWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DepositWidget()
}
