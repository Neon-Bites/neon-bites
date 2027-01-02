// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

/** What cookers, plates, customers and the other things on screen have in common. */
abstract class Entity : Thing() {
    open var def: Obj?
        get() = null
        set(_) {}
    open var slots: Arr?
        get() = null
        set(_) {}
    open var bins: Arr?
        get() = null
        set(_) {}
    open var active: Boolean?
        get() = null
        set(_) {}
    open var dish: Obj?
        get() = null
        set(_) {}
    open var cups: Any?
        get() = null
        set(_) {}
    open var items: Arr?
        get() = null
        set(_) {}
    open var grab: Boolean?
        get() = null
        set(_) {}
    open var state: String?
        get() = null
        set(_) {}
    open val complete: Boolean?
        get() = null
    open var lid: Double?
        get() = null
        set(_) {}
    open var rude: Any?
        get() = null
        set(_) {}
    open var gone_: String?
        get() = null
        set(_) {}
    open var order: Arr?
        get() = null
        set(_) {}
    open var reg: Obj?
        get() = null
        set(_) {}
    open val frac: Double?
        get() = null
    open var hearts: Double?
        get() = null
        set(_) {}
    open var food: Any?
        get() = null
        set(_) {}
    open var critic: Boolean?
        get() = null
        set(_) {}
    open var who: Any?
        get() = null
        set(_) {}
    open var x: Any?
        get() = null
        set(_) {}
    open var says: Obj?
        get() = null
        set(_) {}
    open var stay: Double?
        get() = null
        set(_) {}
    open var end: Double?
        get() = null
        set(_) {}
    open var joy: Double?
        get() = null
        set(_) {}
    open var nag: Double?
        get() = null
        set(_) {}
    open var sulk: Double?
        get() = null
        set(_) {}
    open var wordT: Double?
        get() = null
        set(_) {}
    open var line: String?
        get() = null
        set(_) {}
    open var marks: Obj?
        get() = null
        set(_) {}
    open var h: Double?
        get() = null
        set(_) {}
    open var w: Any?
        get() = null
        set(_) {}
    open var y: Double?
        get() = null
        set(_) {}
    open val ready: Boolean?
        get() = null
    open val empty: Any?
        get() = null
    open fun update(a0: Double, a1: Game?): Unit {}
    open fun tap(a0: Any?, a1: Double?, a2: Any?): Boolean? = null
    open fun nearest(a0: Any?, a1: Double?): Any? = null
    open fun binAt(a0: Any?, a1: Double?): Obj? = null
    open fun accept(a0: Any?, a1: Obj?): Boolean? = null
    open fun add(a0: Any?, a1: Obj?): Boolean? = null
    open fun give(a0: Any?, a1: Obj?): Any? = null
    open fun leave(a0: Boolean): Any? = null
    open fun draw(a0: Ctx, a1: Double, a2: Game?): Unit {}
    open fun reheat(a0: Double): Any? = null
    open fun empty(): Any? = null
}
