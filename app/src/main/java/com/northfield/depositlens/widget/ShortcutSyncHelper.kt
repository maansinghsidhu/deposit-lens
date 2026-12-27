package com.northfield.depositlens.widget

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.northfield.depositlens.MainActivity
import com.northfield.depositlens.R
import com.northfield.depositlens.domain.TurnoverUnit

object ShortcutSyncHelper {

    const val EXTRA_UNIT_ID = "extra_unit_id"
    const val ACTION_OPEN_UNIT = "com.northfield.depositlens.ACTION_OPEN_UNIT"

    fun syncUnitShortcuts(context: Context, activeUnits: List<TurnoverUnit>) {
        runCatching {
            val maxSlots = (ShortcutManagerCompat.getMaxShortcutCountPerActivity(context) - 2)
                .coerceIn(0, 3)
            val shortcuts = activeUnits.take(maxSlots).map { unit ->
                val intent = Intent(context, MainActivity::class.java).apply {
                    action = ACTION_OPEN_UNIT
                    putExtra(EXTRA_UNIT_ID, unit.id)
                }
                ShortcutInfoCompat.Builder(context, "unit_${unit.id}")
                    .setShortLabel(unit.unitName.take(18))
                    .setLongLabel("${unit.unitName} · ${unit.tenantName}".take(38))
                    .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
                    .setIntent(intent)
                    .build()
            }
            ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
        }
    }
}
