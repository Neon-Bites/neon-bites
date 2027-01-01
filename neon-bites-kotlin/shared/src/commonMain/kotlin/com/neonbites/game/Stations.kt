// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Stations {

    fun setup() {

    }

    fun makeStation(def: Obj): Entity {
        if ((def.s("kind") == "cook")) {
            return CookStation(def)
        }
        if ((def.s("kind") == "source")) {
            return SourceStation(def)
        }
        return TrashStation(def)
    }
}
