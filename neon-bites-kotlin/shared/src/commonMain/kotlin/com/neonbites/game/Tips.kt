// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Tips {
    var last: String? = null

    fun setup() {
        last = ""
    }

    fun list(): Arr {
        val next: Arr? = (CONFIG.SHOPS.entries().filter { _t308, _ ->
            val _t309 = (_t308 as Arr)
            val id: String = _t309.s(0)
            !Save.owns(id)
        }.sort { _a, _b ->
            val a = (_a as Arr)
            val b = (_b as Arr)
            (num(a.o(1)["cost"]) - num(b.o(1)["cost"]))
        }[0] as Arr?)
        val more: Double? = (if ((next != null)) (num(next!!.o(1)["cost"]) - num(Save.data["coins"])) else null)
        return arr("Watch the hearts! Serve whoever is running out of patience first.", "Serve customers quickly one after another to build a combo and earn more.", "Fill the HEAT bar to start Fever. Tips are doubled while it lasts!", CONFIG.ruin()!!.s("combo"), "Plates full? Drag finished food into the ${CONFIG.keeper().lowercase()}.", "Food in the ${CONFIG.keeper().lowercase()} goes off. Tap ${CONFIG.reheatWord()} to save it, but it only works once.", "Ice cream goes in a freezer and sushi in a fridge. Cold food lasts longer there!", "Pour drinks before anyone asks. Drag full cups onto the drinks rack, where they wait.", "The faster you serve, the bigger the tip.", "Big shift coming up? The SHOP sells extra time and money boosts.", "Read what customers say! Their reviews make your restaurant better or worse.", "A FAMOUS restaurant gets more customers and 50% bigger tips.", (if (CONFIG.servedCold()) "Food left too long on a plate is not fresh any more, and customers complain." else "Steam means the food is hot. Left too long on the plate, it goes cold and customers complain."), CONFIG.ruin()!!.s("clear"), "Earn almost three times the goal to get all 3 stars.", "The food critic or the boss drops in? Good food, in time! Their review counts five times.", "Auto server or auto cook? You can only have one of them in each restaurant.", "ACHIEVEMENTS give prizes like 2x money for a whole shift. You choose when to use them.", "Every shift has a challenge. Finish it for extra shells.", "A popular restaurant gets decorations. A bad one gets cobwebs!", "Made the wrong thing? Drag it into the trash.", "Upgrades only work in the shop where you buy them.", "Every shop has one gold upgrade that does something special.", "A red ! means there is something you can afford to buy.", "When the sun goes down it is Neon Rush! Everyone pays 50% more.", "Save finished food for the last 30 seconds. Neon Rush pays more!", "Seagull! Tap it before it reaches your food and you get a few shells.", "A rude customer who will not pay? Tap PAY UP! quickly, or kick them out.", "Kick out a rude customer and everyone else in the queue cheers up.", "Regulars remember you. Serve them often to earn hearts and gifts.", ({ r_: Obj? ->
            var r: Obj? = r_
            "${r!!.s("name")} is a regular. ${str((r!!["quirk"] as String?))}."
        })((Regulars.LIST[num((Regulars.here()[floor((random() * 8.0))] as Double?))] as Obj?)), "Zoom out on the map to see the whole town.", "Psst! 10 secret codes are hidden around the game. Your CODE BOOK in SETTINGS has hints.", "See something floating on the sea? Tap it!", "Strange visitors pass by the beach. Tap them! Page 2 of your CODE BOOK has hints.", "Tap the stars under your restaurant to read what customers think.", "Medium pays 10% more on every order, and Hard pays 25% more.", "Harder shops sell their food for more shells.").concat((if (CONFIG.customOrders()) arr("Every topping on an order earns you an extra shell.", "Check the little pictures under the food. They show which toppings to add.") else arr("Want a challenge? Medium and Hard add toppings and more customers."))).concat((if (!(next != null)) arr("You own every shop in town. Amazing!") else (if ((num(more) > 0.0)) arr("Only ${CONFIG.CURRENCY}${GUI.num2(more)} more to open ${str(next!!.o(1)["name"])}!") else arr("You have enough shells to open ${str(next!!.o(1)["name"])}. Check the map!"))))
    }

    fun pick(): String? {
        val l: Arr = Tips.list().filter { _t, _ ->
            val t = (_t as String)
            (t != Tips.last)
        }
        return run { Tips.last = (l[floor((random() * l.len))] as String?); Tips.last }
    }
}
