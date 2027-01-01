// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Customers {
    lateinit var LOOKS: Obj

    fun setup() {
        LOOKS = obj("skins" to arr("#ffd7b5", "#f1b98a", "#c98a5a", "#8d5a3b", "#5e3b26"), "hairs" to arr("#1b1b2f", "#ff2e88", "#22e4ff", "#ffe14d", "#7a3dff", "#3b2416"), "shirts" to arr("#ff2e88", "#22e4ff", "#39ff88", "#ffb35c", "#8a4fff", "#ff5a36"), "caps" to arr(null, null, "#ff2e88", "#22e4ff", "#ffe14d"))
    }
}
