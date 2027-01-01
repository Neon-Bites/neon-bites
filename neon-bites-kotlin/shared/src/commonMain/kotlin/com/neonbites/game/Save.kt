// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Save {
    lateinit var KEY: String
    lateinit var data: Obj
    var locked: Boolean = false

    fun setup() {
        KEY = "neonBites.save.v1"
        data = obj("coins" to 0.0, "unlocked" to 1.0, "stars" to obj(), "upg" to obj(), "difficulty" to "normal", "shop" to "hotdog", "owned" to arr("hotdog"), "prog" to obj())
        locked = false
    }

    fun load() {
        parseJson(Host.readSave())?.let { s -> for (k in s.keys()) { val v = s[str(k)]; if (v != null) data[str(k)] = v } }          // a damaged save must never stop the game
        if (CONFIG.DIFFICULTY[data.s("difficulty")] == null) data["difficulty"] = "normal"
        if (!data.a("owned").has("hotdog")) data.a("owned").push("hotdog")
        if (data["shopUpg"] == null) data["shopUpg"] = obj()
        if (CONFIG.SHOPS[data.s("shop")] == null) data["shop"] = "hotdog"
        CONFIG.useShop(data.s("shop"))
        Sfx.muted = data["muted"] == true; Sfx.musicOff = data["musicOff"] == true
        Sfx.musicVol = (data["musicVol"] as Double?) ?: 0.7; Sfx.soundVol = (data["soundVol"] as Double?) ?: 0.7
    }

    fun flipSound() {
        Sfx.muted = !Sfx.muted
        if ((!Sfx.muted && (Sfx.soundVol < 0.05))) {
            Sfx.soundVol = 0.7
        }
        Save.keepSound()
    }

    fun flipMusic() {
        Sfx.musicOff = !Sfx.musicOff
        if ((!Sfx.musicOff && (Sfx.musicVol < 0.05))) {
            Sfx.musicVol = 0.7
        }
        Save.keepSound()
    }

    fun setVol(music: Boolean, v: Double) {
        if (music) {
            Sfx.musicVol = v
            Sfx.musicOff = (v == 0.0)
        } else {
            Sfx.soundVol = v
            Sfx.muted = (v == 0.0)
        }
    }

    fun keepSound() {
        val d: Obj = Save.data
        d["muted"] = Sfx.muted
        d["musicOff"] = Sfx.musicOff
        d["musicVol"] = Sfx.musicVol
        d["soundVol"] = Sfx.soundVol
        Save.write()
    }

    fun write() { if (!locked) Host.writeSave(toJson(data)) }

    fun upg(key: String?): Double {
        return ((((((Save.data["shopUpg"] as Obj?) ?: obj())[str((Save.data["shop"] as String?))] as Obj?) ?: obj())[str(key)] as Double?)).let { _t177 -> if (truthy(_t177)) num(_t177) else 0.0 }
    }

    fun setUpg(key: String?, lvl: Double) {
        val s: Obj? = (Save.data["shopUpg"] as Obj?)
        (run { s!![str((Save.data["shop"] as String?))] = ((s!![str((Save.data["shop"] as String?))] as Obj?) ?: obj()); (s!![str((Save.data["shop"] as String?))] as Obj?) })!![str(key)] = lvl
        Save.write()
    }

    fun owns(id: String?): Boolean {
        return Save.data.a("owned").has(id)
    }

    fun switchShop(id: String?) {
        val d: Obj = Save.data
        d.o("prog")[str((d["shop"] as String?))] = obj("unlocked" to d.d("unlocked"), "stars" to d.o("stars"))
        val p: Obj = ((d.o("prog")[str(id)] as Obj?) ?: obj("unlocked" to 1.0, "stars" to obj()))
        d["shop"] = id
        d["unlocked"] = p.d("unlocked")
        d["stars"] = p.o("stars")
        Sprites.CONFIG_useShop(id)
        Save.write()
    }

    fun buy(id: String?): Boolean {
        val s: Obj? = (CONFIG.SHOPS[str(id)] as Obj?)
        if ((Save.owns(id) || (num(Save.data["coins"]) < num(s!!["cost"])))) {
            return false
        }
        Save.data["coins"] = num(Save.data["coins"]) - num(s!!["cost"])
        Save.data.a("owned").push(id)
        Save.switchShop(id)
        return true
    }

    fun reset() {
        Save.data = obj("coins" to 0.0, "unlocked" to 1.0, "stars" to obj(), "upg" to obj(), "shopUpg" to obj(), "difficulty" to Save.data.s("difficulty").let { _t179 -> if (truthy(_t179)) _t179 else "normal" }, "muted" to Sfx.muted, "musicOff" to Sfx.musicOff, "musicVol" to Sfx.musicVol, "soundVol" to Sfx.soundVol, "giftN" to (Save.data["giftN"] as Double?).let { _t181 -> if (truthy(_t181)) num(_t181) else 0.0 }, "giftDay" to (Save.data["giftDay"] as Double?).let { _t183 -> if (truthy(_t183)) num(_t183) else 0.0 }, "specialDay" to (Save.data["specialDay"] as Double?).let { _t185 -> if (truthy(_t185)) num(_t185) else 0.0 }, "shop" to "hotdog", "owned" to arr("hotdog"), "prog" to obj())
        Sprites.CONFIG_useShop("hotdog")
        Save.write()
    }
}
