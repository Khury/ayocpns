package com.cpns.pematangantiu.data

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf

/** Target nilai pribadi per tes, disimpan di perangkat. */
class TargetStore(context: Context) {
    private val prefs = context.getSharedPreferences("targets", Context.MODE_PRIVATE)
    private val values = mutableStateMapOf<TestType, Int?>().apply {
        TestType.entries.forEach { t -> put(t, prefs.getInt(t.name, -1).takeIf { it >= 0 }) }
    }

    fun target(type: TestType): Int? = values[type]

    fun set(type: TestType, value: Int?) {
        values[type] = value
        prefs.edit().apply { if (value == null) remove(type.name) else putInt(type.name, value) }.apply()
    }
}
