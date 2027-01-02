// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object CONFIG {
    var W: Double = 0.0
    var H: Double = 0.0
    lateinit var CURRENCY: String
    var EARN: Double = 0.0
    lateinit var starsAt: Arr
    var INTRO: Double = 0.0
    lateinit var CUSTOMER_X: Obj
    lateinit var DIFFICULTY: Obj
    lateinit var SPAWN_DELAY: Arr
    var COMBO_WINDOW: Double = 0.0
    var COMBO_STEP: Double = 0.0
    var COMBO_MAX: Double = 0.0
    var HEAT_PER_SERVE: Double = 0.0
    var HEAT_FAST_BONUS: Double = 0.0
    var HEAT_BURN_PENALTY: Double = 0.0
    var HEAT_LEAVE_PENALTY: Double = 0.0
    var FEVER_TIME: Double = 0.0
    lateinit var FOODS: Obj
    lateinit var STATIONS: Arr
    var TOPPINGS: Any? = null
    lateinit var FLAVORS: Obj
    var PLATE_Y: Double = 0.0
    var PLATE_AREA_W: Double = 0.0
    lateinit var RACKS: Obj
    var BASE_PLATES: Double = 0.0
    lateinit var UPGRADES: Obj
    lateinit var WARMER: Obj
    lateinit var COLORS: Obj
    lateinit var SHOPS: Obj
    lateinit var VIEW: Obj
    var BAR: Double = 0.0
    var DESK: Double = 0.0
    var tall: Double = 0.0
    var DRINKS_STATION: Obj? = null
    var TRASH_STATION: Obj? = null
    lateinit var SODA_RACK: Obj
    var PLATE_X: Double = 0.0
    lateinit var SHOP_UPGRADES: Obj
    lateinit var WARMER_UPGRADES: Obj
    lateinit var PAY_UPGRADES: Obj
    lateinit var SERVER_UPGRADES: Obj
    lateinit var CHEF_UPGRADES: Obj
    lateinit var RUIN: Obj
    lateinit var T: Arr
    lateinit var layouts: Arr
    lateinit var DESC: Obj
    lateinit var KEYS: Arr
    lateinit var OWN: Obj
    lateinit var POTS: Obj
    lateinit var MAP: Obj
    lateinit var RUSH: Obj
    lateinit var GULL: Obj
    var THEME: Any? = null
    var MENU: Arr? = null

    fun setup() {
        W = 960.0
        H = 540.0
        CURRENCY = "¤"
        EARN = 0.5
        starsAt = arr(1.0, 1.75, 2.75)
        INTRO = 2.6
        CUSTOMER_X = obj("3" to arr(190.0, 480.0, 770.0), "4" to arr(125.0, 362.0, 598.0, 835.0), "5" to arr(96.0, 288.0, 480.0, 672.0, 864.0))
        DIFFICULTY = obj("easy" to obj("label" to "EASY", "patience" to 1.5, "burn" to 1.6, "target" to 0.7, "pay" to 1.0, "time" to 150.0, "customers" to 3.0, "toppings" to 0.0, "flavors" to 0.0), "normal" to obj("label" to "MEDIUM", "patience" to 1.0, "burn" to 1.0, "target" to 1.0, "pay" to 1.1, "time" to 120.0, "customers" to 4.0, "toppings" to 2.0, "flavors" to 2.0), "hard" to obj("label" to "HARD", "patience" to 0.75, "burn" to 0.7, "target" to 1.3, "pay" to 1.25, "time" to 100.0, "customers" to 5.0, "toppings" to 3.0, "flavors" to 3.0))
        SPAWN_DELAY = arr(1.2, 3.0)
        COMBO_WINDOW = 6.0
        COMBO_STEP = 0.1
        COMBO_MAX = 1.8
        HEAT_PER_SERVE = 18.0
        HEAT_FAST_BONUS = 12.0
        HEAT_BURN_PENALTY = 30.0
        HEAT_LEAVE_PENALTY = 15.0
        FEVER_TIME = 10.0
        FOODS = obj("burger" to obj("name" to "Smash burger", "value" to 9.0), "fries" to obj("name" to "Loaded fries", "value" to 6.0), "soda" to obj("name" to "Neon soda", "value" to 4.0))
        STATIONS = arr(obj("id" to "grill", "kind" to "cook", "label" to "GRILL", "x" to 10.0, "y" to 382.0, "w" to 340.0, "h" to 152.0, "color" to "#ff5a36", "slots" to arr(arr(70.0, 471.0), arr(180.0, 471.0), arr(290.0, 471.0)), "produces" to "patty", "cookTime" to 4.0, "burnTime" to 5.0, "twist" to "flip", "flipWindow" to 3.0), obj("id" to "fryer", "kind" to "cook", "label" to "FRYER", "x" to 358.0, "y" to 382.0, "w" to 250.0, "h" to 152.0, "color" to "#f2a900", "slots" to arr(arr(426.0, 471.0), arr(540.0, 471.0)), "produces" to "fries", "cookTime" to 3.5, "burnTime" to 6.0, "twist" to null), obj("id" to "buns", "kind" to "source", "label" to "BURGER BAR", "x" to 616.0, "y" to 382.0, "w" to 334.0, "h" to 152.0, "color" to "#e8822a", "gives" to "bun"), obj("id" to "drinks", "kind" to "cook", "label" to "DRINKS", "x" to 458.0, "y" to 262.0, "w" to 186.0, "h" to 114.0, "color" to "#d81e1e", "r" to 26.0, "slots" to arr(arr(510.0, 340.0, "cola"), arr(592.0, 340.0, "cola")), "hardSlots" to arr(arr(492.0, 340.0, "cola"), arr(551.0, 340.0, "orange"), arr(610.0, 340.0, "lemon")), "produces" to "soda", "cookTime" to 2.2, "burnTime" to Double.POSITIVE_INFINITY, "twist" to "autorefill"), obj("id" to "trash", "kind" to "trash", "label" to "TRASH", "x" to 804.0, "y" to 262.0, "w" to 146.0, "h" to 114.0, "color" to "#3a9a4a"))
        TOPPINGS = arr("cheese", "lettuce", "tomato")
        FLAVORS = obj("cola" to obj("name" to "Cola", "color" to "#7a2e0e", "dark" to "#3a1004"), "orange" to obj("name" to "Orange", "color" to "#ff9a1a", "dark" to "#d9620a"), "lemon" to obj("name" to "Lemonade", "color" to "#fff07a", "dark" to "#e8c62a"))
        PLATE_Y = 300.0
        PLATE_AREA_W = 320.0
        RACKS = obj("fries" to obj("x" to 324.0, "y" to 262.0, "w" to 130.0, "h" to 114.0, "cups" to 3.0, "item" to "fries", "label" to "FRIES", "color" to "#f2a900"), "soda" to obj("x" to 648.0, "y" to 262.0, "w" to 152.0, "h" to 114.0, "cups" to 3.0, "item" to "soda", "label" to "DRINKS", "color" to "#d81e1e"))
        BASE_PLATES = 2.0
        UPGRADES = obj("speed" to obj("name" to "Turbo burners", "desc" to "Everything cooks faster", "costs" to arr(80.0, 180.0, 320.0), "mult" to arr(1.0, 0.8, 0.65, 0.5)), "plates" to obj("name" to "Extra plate", "desc" to "Assemble more at once", "costs" to arr(100.0, 240.0)), "value" to obj("name" to "Premium menu", "desc" to "Every item sells for more", "costs" to arr(120.0, 260.0, 440.0)), "refill" to obj("name" to "Auto-refill", "desc" to "Drink machine restarts itself", "costs" to arr(160.0)), "patience" to obj("name" to "Comfy benches", "desc" to "Customers wait 15% longer", "costs" to arr(140.0, 300.0, 520.0), "mult" to arr(1.0, 1.15, 1.3, 1.45)), "tips" to obj("name" to "Tip jar", "desc" to "Happy customers tip more", "costs" to arr(120.0, 280.0, 480.0)), "nonstick" to obj("name" to "Non-stick pans", "desc" to "Food takes longer to burn", "costs" to arr(140.0, 320.0), "mult" to arr(1.0, 1.35, 1.7)), "fever" to obj("name" to "Party lights", "desc" to "Fever (Double Tips) lasts +4s", "costs" to arr(180.0, 400.0)), "keepwarm" to obj("name" to "Better warmer", "desc" to "Warmer food lasts longer", "costs" to arr(100.0, 220.0, 380.0), "mult" to arr(1.0, 1.4, 1.8, 2.2)), "autobin" to obj("name" to "Auto-bin", "desc" to "Spoiled food bins itself", "costs" to arr(200.0)), "server" to obj("name" to "Auto server", "desc" to "Slowly serves ready food", "costs" to arr(400.0, 900.0, 1600.0), "every" to arr(0.0, 9.0, 7.0, 5.0), "not" to "chef"), "chef" to obj("name" to "Auto cook", "desc" to "Slowly cooks the orders", "costs" to arr(400.0, 900.0, 1600.0), "every" to arr(0.0, 9.0, 7.0, 5.0), "not" to "server"), "pay" to obj("name" to "Famous chef", "desc" to "Customers pay 5% more", "costs" to arr(180.0, 360.0, 640.0, 1040.0, 1600.0), "mult" to arr(1.0, 1.05, 1.1, 1.15, 1.2, 1.25)))
        WARMER = obj("fresh" to 18.0, "cold" to 9.0, "reheat" to 1.8, "again" to 9.0, "box" to 1.5)
        COLORS = obj("pink" to "#ff2e88", "cyan" to "#22e4ff", "yellow" to "#ffe14d", "green" to "#39ff88", "red" to "#ff3b3b", "white" to "#ffffff", "ink" to "#0b0418", "steel" to "#3a3355")
        CONFIG.SHOPS = obj("beach" to obj("layout" to obj("theme" to "steel", "cookLeft" to true, "plates" to 0.0, "drinks" to 458.0, "rack" to 648.0, "trash" to 804.0), "name" to "Bun Intended", "tagline" to "build burgers bun-by-bun by the sea", "cost" to 3200.0, "difficulty" to "MEDIUM", "color" to "#ff9a1a", "icon" to "burger", "tint" to (null as String?), "main" to "burger", "food" to obj("name" to "Smash burger", "value" to 12.0), "toppings" to arr("cheese", "lettuce", "tomato"), "cook" to obj("id" to "grill", "label" to "GRILL", "color" to "#ff5a36", "produces" to "patty", "cookTime" to 4.0, "burnTime" to 5.0, "twist" to "flip", "flipWindow" to 3.0), "bar" to obj("label" to "BURGER BAR", "color" to "#e8822a", "gives" to "bun")), "pizza" to obj("layout" to obj("theme" to "stone", "cookLeft" to false, "plates" to 506.0, "drinks" to 10.0, "rack" to 200.0, "trash" to 356.0), "name" to "Slice Slice Baby", "tagline" to "wood-fired pizza on the pier", "cost" to 2200.0, "difficulty" to "MEDIUM", "color" to "#e8262a", "icon" to "pizza", "tint" to "rgba(255,120,40,.18)", "main" to "pizza", "food" to obj("name" to "Pizza", "value" to 11.0), "toppings" to arr("pepperoni", "mushroom", "olive"), "cook" to obj("id" to "oven", "base" to "oven", "label" to "PIZZA OVEN", "color" to "#c0392b", "produces" to "pizza", "cookTime" to 4.5, "burnTime" to 5.0, "twist" to "flip", "flipWindow" to 3.0, "flipLabel" to "TURN!"), "bar" to obj("label" to "PIZZA TOPPINGS", "color" to "#c0392b")), "taco" to obj("layout" to obj("theme" to "tile", "cookLeft" to true, "plates" to 196.0, "drinks" to 10.0, "rack" to 650.0, "trash" to 806.0), "name" to "Taco 'Bout It", "tagline" to "spicy tacos on the cliffs", "cost" to 4500.0, "difficulty" to "HARD", "color" to "#2fbf6a", "icon" to "taco", "tint" to "rgba(255,60,140,.14)", "foodShare" to 0.8, "main" to "taco", "food" to obj("name" to "Street taco", "value" to 13.0), "toppings" to arr("salsa", "guac", "sourcream"), "cook" to obj("id" to "plancha", "base" to "grill", "label" to "TACO GRILL", "color" to "#ff5a36", "produces" to "taco", "cookTime" to 3.8, "burnTime" to 4.5, "twist" to "flip", "flipWindow" to 2.6), "bar" to obj("label" to "TACO TOPPINGS", "color" to "#2fbf6a")), "ramen" to obj("layout" to obj("theme" to "wood", "cookLeft" to false, "plates" to 316.0, "drinks" to 764.0, "rack" to 10.0, "trash" to 166.0), "name" to "Oodles of Noodles", "tagline" to "midnight noodles in the harbour", "cost" to 6000.0, "difficulty" to "HARD", "color" to "#ff2e88", "icon" to "ramen", "tint" to "rgba(80,40,160,.22)", "main" to "ramen", "food" to obj("name" to "Midnight ramen", "value" to 14.0), "toppings" to arr("egg", "nori", "pork"), "cook" to obj("id" to "ramen", "base" to "pot", "label" to "RAMEN POT", "color" to "#ff2e88", "r" to 42.0, "produces" to "ramen", "cookTime" to 5.0, "burnTime" to 8.0, "twist" to "stir", "stirAt" to 0.4, "stirWindow" to 2.5, "burntLabel" to "SOGGY", "startLabel" to "BOIL", "wet" to true), "bar" to obj("label" to "RAMEN TOPPINGS", "color" to "#ff2e88")), "hotdog" to obj("layout" to obj("theme" to "steel", "cookLeft" to true, "plates" to 506.0, "drinks" to 10.0, "rack" to 200.0, "trash" to 356.0), "name" to "Top Dog", "tagline" to "snappy dogs by the boats", "cost" to 0.0, "difficulty" to "EASY", "color" to "#e8402a", "icon" to "hotdog", "tint" to "rgba(255,200,60,.14)", "main" to "hotdog", "food" to obj("name" to "Hot dog", "value" to 9.0), "toppings" to arr("ketchup", "mustard", "onion"), "cook" to obj("id" to "roller", "base" to "grill", "label" to "HOT DOG GRILL", "color" to "#e8402a", "produces" to "hotdog", "cookTime" to 3.0, "burnTime" to 6.5, "twist" to "flip", "flipWindow" to 3.8, "flipLabel" to "ROLL!"), "bar" to obj("label" to "SAUCE BAR", "color" to "#e8a01a")), "donut" to obj("layout" to obj("theme" to "tile", "cookLeft" to false, "plates" to 0.0, "drinks" to 458.0, "rack" to 648.0, "trash" to 804.0), "name" to "Glaze of Glory", "tagline" to "glazed rings on the boardwalk", "cost" to 1200.0, "difficulty" to "EASY", "color" to "#ff7ac0", "icon" to "donut", "tint" to "rgba(255,120,200,.16)", "main" to "donut", "food" to obj("name" to "Donut", "value" to 10.0), "toppings" to arr("chocolate", "pinkglaze", "sprinkles"), "cook" to obj("id" to "donutfryer", "base" to "fryer", "label" to "DONUT FRYER", "color" to "#ff7ac0", "produces" to "donut", "cookTime" to 3.2, "burnTime" to 5.8, "twist" to "flip", "flipWindow" to 3.4), "bar" to obj("label" to "GLAZE BAR", "color" to "#ff7ac0")), "sushi" to obj("layout" to obj("theme" to "wood", "cookLeft" to true, "plates" to 196.0, "drinks" to 10.0, "rack" to 650.0, "trash" to 806.0), "name" to "How We Roll", "tagline" to "fresh rolls on the water", "cost" to 7500.0, "difficulty" to "EXPERT", "color" to "#2fb8c8", "icon" to "sushi", "tint" to "rgba(40,120,200,.18)", "main" to "sushi", "food" to obj("name" to "Sushi roll", "value" to 16.0), "toppings" to arr("salmon", "avocado", "roe"), "cook" to obj("id" to "ricepot", "base" to "pot", "r" to 42.0, "label" to "SUSHI RICE", "color" to "#2fb8c8", "produces" to "sushi", "cookTime" to 4.6, "burnTime" to 7.0, "twist" to "stir", "stirAt" to 0.45, "stirWindow" to 2.2, "burntLabel" to "MUSHY", "startLabel" to "COOK", "wet" to true), "bar" to obj("label" to "FISH BAR", "color" to "#2fb8c8")))
        CONFIG.VIEW = obj("x" to 0.0, "y" to 0.0, "MAX_X" to 200.0, "MAX_Y" to 100.0)
        CONFIG.BAR = 49.0
        CONFIG.DESK = 258.0
        CONFIG.tall = 1.0
        CONFIG.DRINKS_STATION = (CONFIG.STATIONS.find { _s, _ ->
            val s = (_s as Obj)
            (s.s("id") == "drinks")
        } as Obj?)
        CONFIG.TRASH_STATION = (CONFIG.STATIONS.find { _s, _ ->
            val s = (_s as Obj)
            (s.s("id") == "trash")
        } as Obj?)
        CONFIG.PLATE_AREA_W = 302.0
        CONFIG.SODA_RACK = CONFIG.RACKS.o("soda")
        CONFIG.RACKS = obj("soda" to CONFIG.SODA_RACK)
        CONFIG.PLATE_X = 0.0
        CONFIG.SHOP_UPGRADES = obj("beach" to obj("special" to obj("key" to "autoflip", "name" to "★ Robo spatula", "desc" to "Burgers flip themselves", "costs" to arr(1300.0)), "costMult" to 1.8, "names" to obj("speed" to arr("Turbo grill", "Patties cook faster"), "plates" to arr("Extra burger tray", "Build more burgers at once"), "value" to arr("Angus beef", "Every item sells for more"), "refill" to arr("Soda fountain", "Drink machine restarts itself"), "patience" to arr("Beach umbrellas", "Customers wait 15% longer"), "tips" to arr("Surf-shack tip jar", "Happy customers tip more"), "nonstick" to arr("Cast-iron griddle", "Patties take longer to burn"), "fever" to arr("Beach party speakers", "Fever lasts +4s"))), "pizza" to obj("special" to obj("key" to "autopeel", "name" to "★ Pizza peel", "desc" to "Pizzas hop onto the plates", "costs" to arr(1200.0)), "costMult" to 1.5, "names" to obj("speed" to arr("Hotter wood fire", "Pizzas bake faster"), "plates" to arr("Extra pizza board", "Hold more pizzas at once"), "value" to arr("Buffalo mozzarella", "Every item sells for more"), "refill" to arr("Italian soda tap", "Drink machine restarts itself"), "patience" to arr("Pier deck chairs", "Customers wait 15% longer"), "tips" to arr("Accordion player", "Happy customers tip more"), "nonstick" to arr("Stone baking floor", "Pizzas take longer to burn"), "fever" to arr("Pier fairy lights", "Fever lasts +4s"))), "taco" to obj("special" to obj("key" to "combo", "name" to "★ Fiesta combo", "desc" to "Combos grow 50% faster", "costs" to arr(900.0, 1400.0)), "costMult" to 2.1, "names" to obj("speed" to arr("Comal upgrade", "Tacos cook faster"), "plates" to arr("Extra taco rack", "Hold more tacos at once"), "value" to arr("Fresh corn tortillas", "Every item sells for more"), "refill" to arr("Agua fresca jug", "Drink machine restarts itself"), "patience" to arr("Shady cliff tables", "Customers wait 15% longer"), "tips" to arr("Mariachi band", "Happy customers tip more"), "nonstick" to arr("Seasoned plancha", "Tacos take longer to burn"), "fever" to arr("Fiesta piñatas", "Fever lasts +4s"))), "ramen" to obj("special" to obj("key" to "autostir", "name" to "★ Noodle robot", "desc" to "Pots stir themselves", "costs" to arr(1500.0)), "costMult" to 2.4, "names" to obj("speed" to arr("Pressure pot", "Ramen boils faster"), "plates" to arr("Extra bowl stand", "Hold more bowls at once"), "value" to arr("Rich tonkotsu broth", "Every item sells for more"), "refill" to arr("Ramune cooler", "Drink machine restarts itself"), "patience" to arr("Warm noren curtains", "Customers wait 15% longer"), "tips" to arr("Lucky cat", "Happy customers tip more"), "nonstick" to arr("Slow simmer burner", "Noodles go soggy slower"), "fever" to arr("Paper lanterns", "Fever lasts +4s"))))
        CONFIG.SHOP_UPGRADES["hotdog"] = obj("special" to obj("key" to "autoflip", "name" to "★ Roller grill", "desc" to "Hot dogs turn themselves", "costs" to arr(800.0)), "costMult" to 1.0, "names" to obj("speed" to arr("Hotter rollers", "Hot dogs cook faster"), "plates" to arr("Extra bun tray", "Hold more hot dogs at once"), "value" to arr("Gourmet franks", "Every item sells for more"), "refill" to arr("Lemonade barrel", "Drink machine restarts itself"), "patience" to arr("Dockside benches", "Customers wait 15% longer"), "tips" to arr("Sea shanty singer", "Happy customers tip more"), "nonstick" to arr("Steel rollers", "Hot dogs take longer to burn"), "fever" to arr("Ship horns", "Fever lasts +4s")))
        CONFIG.SHOP_UPGRADES["donut"] = obj("special" to obj("key" to "autopeel", "name" to "★ Donut conveyor", "desc" to "Donuts hop onto the plates", "costs" to arr(1000.0)), "costMult" to 1.2, "names" to obj("speed" to arr("Bigger fryer", "Donuts fry faster"), "plates" to arr("Extra display tray", "Hold more donuts at once"), "value" to arr("Fancy flour", "Every item sells for more"), "refill" to arr("Milkshake machine", "Drink machine restarts itself"), "patience" to arr("Cosy booths", "Customers wait 15% longer"), "tips" to arr("Free coffee refills", "Happy customers tip more"), "nonstick" to arr("Thermo fryer", "Donuts take longer to burn"), "fever" to arr("Disco ball", "Fever lasts +4s")))
        CONFIG.SHOP_UPGRADES["sushi"] = obj("special" to obj("key" to "autostir", "name" to "★ Rice robot", "desc" to "Rice stirs itself", "costs" to arr(1600.0)), "costMult" to 2.8, "names" to obj("speed" to arr("Fast rice cooker", "Rice cooks faster"), "plates" to arr("Extra sushi boat", "Hold more rolls at once"), "value" to arr("Premium fish", "Every item sells for more"), "refill" to arr("Green tea urn", "Drink machine restarts itself"), "patience" to arr("Tatami mats", "Customers wait 15% longer"), "tips" to arr("Zen garden", "Happy customers tip more"), "nonstick" to arr("Wooden hangiri", "Rice goes mushy slower"), "fever" to arr("Taiko drums", "Fever lasts +4s")))
        CONFIG.WARMER_UPGRADES = obj("hotdog" to arr("Steamy bun box", "Hungry seagull"), "donut" to arr("Glass donut dome", "Crumb sweeper"), "pizza" to arr("Insulated pizza box", "Leftovers chute"), "beach" to arr("Foil burger wraps", "Beach clean-up bot"), "taco" to arr("Tortilla blanket", "Cactus compactor"), "ramen" to arr("Lidded bowls", "Alley cat"), "sushi" to arr("Fresh wasabi leaves", "Pelican pal"), "crepe" to arr("Warm crêpe cloche", "Tidy pigeon"), "waffle" to arr("Waffle cosy", "Wagon waste chute"), "kebab" to arr("Thick foil wraps", "Pop-up bin"), "dumpling" to arr("Double bamboo lids", "Harbour otter"), "pho" to arr("Clay bowl covers", "Compost robot"), "curry" to arr("Copper tiffin tins", "Clever crow"), "fishchips" to arr("Newspaper wraps", "Greedy gull"), "bbq" to arr("Butcher paper wrap", "Bin raccoon"), "paella" to arr("Heavy pan lids", "Plaza sweeper"), "icecream" to arr("Frosty dome", "Melt drain"))
        CONFIG.PAY_UPGRADES = obj("hotdog" to "Secret mustard", "donut" to "Golden sprinkles", "pizza" to "Nonna's recipe", "beach" to "Famous burger sauce", "taco" to "Abuela's salsa", "ramen" to "Master broth", "sushi" to "Sushi master", "crepe" to "French flair", "waffle" to "Royal waffles", "kebab" to "Secret spice mix", "dumpling" to "Grandma's folds", "pho" to "Family recipe", "curry" to "Rare saffron", "fishchips" to "Catch of the day", "bbq" to "Prize-winning rub", "paella" to "Seafood deluxe", "icecream" to "Gelato award")
        CONFIG.SERVER_UPGRADES = obj("hotdog" to "Trained sea lion", "donut" to "Roller-skate waiter", "pizza" to "Cousin Luigi", "beach" to "Surfing waiter", "taco" to "Helpful burro", "ramen" to "Noodle ninja", "sushi" to "Sushi belt", "crepe" to "Polite garçon", "waffle" to "Puppy on wheels", "kebab" to "Serving drone", "dumpling" to "Panda porter", "pho" to "Bicycle waiter", "curry" to "Tiffin runner", "fishchips" to "Old sea captain", "bbq" to "Rodeo waiter", "paella" to "Dancing waiter", "icecream" to "Penguin waiter")
        CONFIG.CHEF_UPGRADES = obj("hotdog" to "Parrot cook", "donut" to "Night baker", "pizza" to "Nonna Rosa", "beach" to "Crab with a spatula", "taco" to "Cactus cook", "ramen" to "Broth robot", "sushi" to "Octopus chef", "crepe" to "Crêpe machine", "waffle" to "Waffle robot", "kebab" to "Grill robot", "dumpling" to "Panda cook", "pho" to "Heron cook", "curry" to "Elephant cook", "fishchips" to "Otter at the fryer", "bbq" to "Bear pitmaster", "paella" to "Paella robot", "icecream" to "Polar bear")
        CONFIG.RUIN = obj("burn" to obj("verb" to "burns", "task" to "Burn nothing at all", "turbo" to "Everything cooks much faster. And burns faster!", "name" to "It smells burnt", "count" to "smelled something burnt", "short" to "Don't let it burn", "how" to "Take food off in time, and tap burnt food to clear it away.", "combo" to "Burning food breaks your combo, so keep an eye on what is cooking.", "clear" to "Customers can smell burnt food. Tap it to clear it away before you serve!"), "melt" to obj("verb" to "melts", "task" to "Let nothing melt", "turbo" to "Ice cream is ready much faster. And melts faster!", "name" to "They see melted ice cream", "count" to "saw melted ice cream", "short" to "Don't let it melt", "how" to "Take ice cream out in time, and tap melted ice cream to clear it away.", "combo" to "Melted ice cream breaks your combo, so keep an eye on the machine.", "clear" to "Customers do not like a sticky mess. Tap melted ice cream to clear it away before you serve!"), "soggy" to obj("verb" to "goes soggy", "task" to "Let nothing go soggy", "turbo" to "Everything cooks much faster. And goes soggy faster!", "name" to "They see overcooked food", "count" to "saw overcooked food", "short" to "Don't overcook it", "how" to "Take food out in time, and tap soggy food to clear it away.", "combo" to "Overcooked food breaks your combo, so keep an eye on the pots.", "clear" to "Customers notice overcooked food. Tap it to clear it away before you serve!"))
        T = arr(arr("crepe", "The Great Escrêpe", "paper-thin crêpes on the promenade", 9000.0, "EXPERT", "Crêpe", 18.0, "grill", "flip", "CRÊPE PAN", arr("strawberry", "banana", "chocsauce"), 3.4, 4.2, 2.4, "#ff8a5a", "stone", "Crêpe robot", arr("Wider crêpe pan", "Extra crêpe plate", "French butter", "Citron pressé tap", "Café chairs", "Street accordion", "Seasoned pan", "Fairy-light awning")), arr("waffle", "Waffley Good", "golden waffles by the lighthouse", 10500.0, "EXPERT", "Waffle", 19.0, "oven", "flip", "WAFFLE IRON", arr("berries", "cream", "syrup"), 3.8, 4.0, 2.3, "#e8a01a", "tile", "Auto-flip iron", arr("Double waffle iron", "Extra waffle tray", "Belgian batter", "Hot cocoa tap", "Wagon parasols", "Lighthouse view", "Non-stick iron", "Waffle party horns")), arr("kebab", "Skewer Crew", "sizzling skewers on the seafront", 12000.0, "EXPERT", "Kebab wrap", 20.0, "grill", "flip", "KEBAB GRILL", arr("onion", "tomato", "chilli"), 3.6, 3.8, 2.2, "#c8402a", "steel", "Rotisserie spit", arr("Charcoal booster", "Extra wrap board", "Marinated lamb", "Ayran fridge", "Seafront stools", "Saz player", "Steel skewers", "Neon kebab sign")), arr("dumpling", "Steam Team", "steamed dumplings in the old harbour", 14000.0, "MASTER", "Dumplings", 21.0, "pot", "stir", "STEAMER", arr("soy", "chillioil", "scallion"), 4.6, 6.0, 2.0, "#d84a3a", "wood", "Steam timer", arr("Bamboo steamer stack", "Extra steamer basket", "Hand-pleated wrappers", "Jasmine tea urn", "Round tables", "Lucky red envelopes", "Gentle steam", "Dragon dance")), arr("pho", "Pho-nomenal", "fragrant noodle soup at sunset", 16000.0, "MASTER", "Pho", 22.0, "pot", "stir", "PHO POT", arr("basil", "lime", "beef"), 5.0, 6.0, 1.9, "#3aa84a", "wood", "Broth robot", arr("Big stock pot", "Extra bowl rack", "12-hour broth", "Iced coffee tap", "Plastic stools", "Street musician", "Low simmer", "Lantern string")), arr("curry", "Curry Up", "spicy curries on the boardwalk", 18500.0, "MASTER", "Curry", 24.0, "pot", "stir", "CURRY POT", arr("naan", "coriander", "yogurt"), 5.2, 5.6, 1.8, "#e8a01a", "tile", "Masala mixer", arr("Tandoor heat", "Extra thali tray", "Fresh spice blend", "Mango lassi tap", "Shady canopy", "Sitar player", "Heavy-base pot", "Festival lights")), arr("fishchips", "Oh My Cod", "proper fish & chips on the pier", 21000.0, "MASTER", "Fish & chips", 25.0, "fryer", "flip", "FISH FRYER", arr("lemon", "peas", "tartar"), 4.0, 3.6, 1.9, "#2a7ac8", "steel", "Batter bot", arr("Bigger fryer", "Extra paper wraps", "Line-caught cod", "Ginger beer tap", "Pier windbreaks", "Brass band", "Clean oil", "Seagull show")), arr("bbq", "Rib Ticklers", "slow-smoked ribs on the dunes", 24000.0, "LEGEND", "BBQ ribs", 27.0, "oven", "flip", "SMOKER", arr("bbqsauce", "coleslaw", "pickle"), 4.6, 3.4, 1.8, "#8a3a1a", "wood", "Pit master", arr("Hotter smoker", "Extra butcher board", "Hickory wood", "Sweet tea barrel", "Picnic benches", "Banjo player", "Low & slow", "Bonfire night")), arr("paella", "Paella Fella", "giant paella pans in the square", 27000.0, "LEGEND", "Paella", 29.0, "pot", "stir", "PAELLA PAN", arr("shrimp", "mussel", "lemon"), 5.4, 5.0, 1.7, "#ffb000", "stone", "Saffron stirrer", arr("Giant paella pan", "Extra serving dish", "Saffron rice", "Sangria-free punch", "Plaza umbrellas", "Flamenco guitar", "Thick-base pan", "Fiesta fireworks")), arr("icecream", "Scoop Dreams", "the finest scoops in the world", 30000.0, "LEGEND", "Sundae", 32.0, "fryer", "flip", "SOFT-SERVE", arr("cherry", "chocsauce", "sprinkles"), 3.0, 2.8, 1.6, "#4ad0ff", "tile", "Swirl machine", arr("Faster churner", "Extra cone holder", "Real vanilla", "Float fountain", "Palm-shade seats", "Ice cream jingle", "Colder swirl machine", "Island carnival")))
        layouts = arr(obj("theme" to "steel", "cookLeft" to true, "plates" to 0.0, "drinks" to 458.0, "rack" to 648.0, "trash" to 804.0), obj("theme" to "steel", "cookLeft" to false, "plates" to 506.0, "drinks" to 10.0, "rack" to 200.0, "trash" to 356.0), obj("theme" to "steel", "cookLeft" to true, "plates" to 196.0, "drinks" to 10.0, "rack" to 650.0, "trash" to 806.0), obj("theme" to "steel", "cookLeft" to false, "plates" to 316.0, "drinks" to 764.0, "rack" to 10.0, "trash" to 166.0))
        DESC = obj("plates" to "Hold more food at once", "value" to "Every item sells for more", "refill" to "Drink machine restarts itself", "patience" to "Customers wait 15% longer", "tips" to "Happy customers tip more", "fever" to "Fever lasts +4s")
        KEYS = arr("speed", "plates", "value", "refill", "patience", "tips", "nonstick", "fever")
        OWN = obj("crepe" to arr("Crêpes cook faster", "Crêpes take longer to burn", "Crêpes flip themselves"), "waffle" to arr("Waffles bake faster", "Waffles take longer to burn", "Waffles flip themselves"), "kebab" to arr("Kebabs grill faster", "Kebabs take longer to burn", "Kebabs turn themselves"), "dumpling" to arr("Dumplings steam faster", "Dumplings go soggy slower", "Steamers shake themselves"), "pho" to arr("Pho boils faster", "Noodles go soggy slower", "Pots stir themselves"), "curry" to arr("Curry cooks faster", "Curry takes longer to burn", "Pots stir themselves"), "fishchips" to arr("Fish fries faster", "Fish takes longer to burn", "Fish flips itself"), "bbq" to arr("Ribs smoke faster", "Ribs take longer to burn", "Ribs baste themselves"), "paella" to arr("Paella cooks faster", "Paella takes longer to burn", "Pans stir themselves"), "icecream" to arr("Makes ice cream faster", "Ice cream melts slower", "Ice cream swirls itself"))
        POTS = obj("dumpling" to obj("startLabel" to "STEAM", "stirLabel" to "SHAKE!", "stirred" to "SHAKEN!", "overLabel" to "STUCK!", "burntLabel" to "SOGGY"), "pho" to obj("startLabel" to "BOIL", "burntLabel" to "SOGGY", "wet" to true), "curry" to obj("startLabel" to "COOK", "burntLabel" to "BURNT"), "paella" to obj("startLabel" to "COOK", "overLabel" to "STUCK!", "burntLabel" to "BURNT"))
        CONFIG.T.forEach { _t1, _i ->
            val _t2 = (_t1 as Arr)
            val id: Any? = _t2[0]
            val name: Any? = _t2[1]
            val tagline: Any? = _t2[2]
            val cost: Any? = _t2[3]
            val difficulty: Any? = _t2[4]
            val food: Any? = _t2[5]
            val value: Any? = _t2[6]
            val base: Any? = _t2[7]
            val twist: Any? = _t2[8]
            val label: Any? = _t2[9]
            val toppings: Any? = _t2[10]
            val cookTime: Any? = _t2[11]
            val burnTime: Any? = _t2[12]
            val win: Any? = _t2[13]
            val color: Any? = _t2[14]
            val theme: Any? = _t2[15]
            val special: Any? = _t2[16]
            val ups: Any? = _t2[17]
            val i = num(_i)
            val flipLabel: String? = (obj("kebab" to "TURN!", "waffle" to "FLIP!", "bbq" to "BASTE!", "icecream" to "SWIRL!", "fishchips" to "FLIP!", "crepe" to "FLIP!")[str(id)] as String?)
            CONFIG.SHOPS[str(id)] = obj("layout" to merged((CONFIG.layouts[(i % 4.0)] as Obj?), obj("theme" to theme)), "name" to name, "tagline" to tagline, "cost" to cost, "difficulty" to difficulty, "color" to color, "icon" to id, "tint" to (null as String?), "main" to id, "food" to obj("name" to food, "value" to value), "toppings" to toppings, "cook" to merged(obj("id" to (str(id) + "cook"), "base" to base, "label" to label, "color" to color, "produces" to id, "cookTime" to cookTime, "burnTime" to burnTime, "twist" to twist), (if (same(twist, "flip")) obj("flipWindow" to win, "flipLabel" to flipLabel) else merged(obj("r" to 42.0, "stirAt" to 0.4, "stirWindow" to win), (CONFIG.POTS[str(id)] as Obj?))), (if (same(id, "icecream")) obj("burntLabel" to "MELTED") else (if (same(id, "bbq")) obj("smoke" to true, "startLabel" to "SMOKE") else obj()))), "bar" to obj("label" to "TOPPINGS", "color" to color))
            CONFIG.SHOP_UPGRADES[str(id)] = obj("special" to (if (same(twist, "flip")) obj("key" to "autoflip", "name" to ("★ " + str(special)), "desc" to (CONFIG.OWN[str(id)] as Arr?)!!.s(2), "costs" to arr((floor(((num(cost) / 6.0) / 10.0) + 0.5) * 10.0))) else obj("key" to "autostir", "name" to ("★ " + str(special)), "desc" to (CONFIG.OWN[str(id)] as Arr?)!!.s(2), "costs" to arr((floor(((num(cost) / 6.0) / 10.0) + 0.5) * 10.0)))), "costMult" to (3.0 + ((i + 1.0) * 0.3)), "names" to fromEntries(CONFIG.KEYS.map { _k, _j ->
                val k = (_k as String)
                val j = num(_j)
                arr(k, arr((at(ups, j) as String?), (if ((k == "speed")) (CONFIG.OWN[str(id)] as Arr?)!!.s(0) else (if ((k == "nonstick")) (CONFIG.OWN[str(id)] as Arr?)!!.s(1) else (CONFIG.DESC[k] as String?)))))
            }))
        }
        CONFIG.MAP = obj("ZOOM" to 0.8, "W" to 2200.0, "H" to 1520.0, "TW" to 550.0, "TH" to 350.0, "plots" to obj("hotdog" to arr(2.0, 0.0), "donut" to arr(4.0, 0.0), "pizza" to arr(6.0, 0.0), "beach" to arr(5.0, 1.0), "taco" to arr(1.0, 1.0), "ramen" to arr(0.0, 2.0), "sushi" to arr(2.0, 2.0), "crepe" to arr(6.0, 2.0), "waffle" to arr(5.0, 3.0), "kebab" to arr(3.0, 3.0), "dumpling" to arr(0.0, 4.0), "pho" to arr(4.0, 4.0), "curry" to arr(6.0, 4.0), "fishchips" to arr(7.0, 5.0), "bbq" to arr(3.0, 5.0), "paella" to arr(2.0, 6.0), "icecream" to arr(4.0, 6.0)))
        for (_t3 in (CONFIG.MAP["plots"] as Obj).entries()) {
            val _t4 = (_t3 as Arr)
            val id: String = _t4.s(0)
            val _t5 = _t4.a(1)
            val i: Double = _t5.d(0)
            val j: Double = _t5.d(1)
            (CONFIG.SHOPS[id] as Obj?)!!["map"] = obj("x" to ((330.0 + (240.0 * i)) * CONFIG.MAP.d("ZOOM")), "y" to ((300.0 + (154.0 * j)) * CONFIG.MAP.d("ZOOM")))
        }
        for (_k in arr("W", "H", "TW", "TH")) {
            val k = (_k as String)
            CONFIG.MAP[k] = CONFIG.MAP.d(k) * CONFIG.MAP.d("ZOOM")
        }
    }

    fun targetFor(lvl: Double): Double {
        return (50.0 + ((lvl - 1.0) * 11.0))
    }

    fun starsFor(coins: Double, target: Double): Double {
        return CONFIG.starsAt.filter { _k, _ ->
            val k = num(_k)
            (coins >= (target * k))
        }.len
    }

    fun menuFor(level: Any? = null): Arr = MENU!!

    fun maxItemsFor(lvl: Double): Double {
        return minOf(3.0, (1.0 + floor(((lvl + 1.0) / 2.0))))
    }

    fun patienceFor(lvl: Double): Double {
        return maxOf(16.0, (30.0 - (lvl * 1.2)))
    }

    fun diff(): Obj {
        return ((CONFIG.DIFFICULTY[Save.data.s("difficulty")] as Obj?) ?: CONFIG.DIFFICULTY.o("normal"))
    }

    fun customOrders(): Boolean {
        return (CONFIG.diff().d("toppings") > 0.0)
    }

    fun flavorList(): Arr {
        return CONFIG.FLAVORS.keys().slice(0.0, CONFIG.diff().d("flavors"))
    }

    fun edgeX(): Double {
        return maxOf(0.0, (num(CONFIG.VIEW["x"]) - 50.0))
    }

    fun fill(ctx: Ctx) {
        val _t126 = CONFIG.VIEW
        val x: Any? = _t126["x"]
        val y: Double? = (_t126["y"] as Double?)
        ctx.fillRect((-num(x)), (-num(y)), (CONFIG.W + (2.0 * num(x))), (CONFIG.H + (2.0 * num(y))))
    }

    fun barZoom(): Double {
        return (1.0 + (num((CONFIG.VIEW["y"] as Double?)) * 0.0024))
    }

    fun folkZoom(): Double {
        return (1.0 + (num((CONFIG.VIEW["y"] as Double?)) * 0.0039))
    }

    fun deskZoom(): Double {
        return (1.0 + (num((CONFIG.VIEW["y"] as Double?)) * 0.0026))
    }

    fun deskY(): Double {
        return ((CONFIG.H + num((CONFIG.VIEW["y"] as Double?))) - ((CONFIG.H - CONFIG.DESK) * CONFIG.deskZoom()))
    }

    fun barEnd(): Double {
        return ((CONFIG.BAR * CONFIG.barZoom()) - num((CONFIG.VIEW["y"] as Double?)))
    }

    fun lift(y: Double?): Double {
        val top: Double = (CONFIG.BAR + 9.0)
        if ((num(y) >= CONFIG.DESK)) {
            return (CONFIG.deskY() + ((num(y) - CONFIG.DESK) * CONFIG.deskZoom()))
        }
        if ((num(y) >= top)) {
            return (CONFIG.deskY() - ((CONFIG.DESK - num(y)) * CONFIG.folkZoom()))
        }
        if ((num(y) <= CONFIG.BAR)) {
            return ((num(y) * CONFIG.barZoom()) - num((CONFIG.VIEW["y"] as Double?)))
        }
        val a: Double = CONFIG.barEnd()
        val b: Double = (CONFIG.deskY() - ((CONFIG.DESK - top) * CONFIG.folkZoom()))
        return (a + (((b - a) * (num(y) - CONFIG.BAR)) / 9.0))
    }

    fun unlift(y: Double?): Double {
        val top: Double = (CONFIG.BAR + 9.0)
        val a: Double = CONFIG.barEnd()
        val b: Double = (CONFIG.deskY() - ((CONFIG.DESK - top) * CONFIG.folkZoom()))
        if ((num(y) >= CONFIG.deskY())) {
            return (CONFIG.DESK + ((num(y) - CONFIG.deskY()) / CONFIG.deskZoom()))
        }
        if ((num(y) >= b)) {
            return (CONFIG.DESK - ((CONFIG.deskY() - num(y)) / CONFIG.folkZoom()))
        }
        if ((num(y) <= a)) {
            return ((num(y) + num((CONFIG.VIEW["y"] as Double?))) / CONFIG.barZoom())
        }
        return (CONFIG.BAR + ((9.0 * (num(y) - a)) / maxOf(0.001, (b - a))))
    }

    fun liftRect(r: Arr): Arr {
        return arr(r[0], CONFIG.lift((r[1] as Double?)), r[2], (CONFIG.lift((num((r[1] as Double?)) + num((r[3] as Double?)))) - CONFIG.lift((r[1] as Double?))))
    }

    fun at2(ctx: Ctx, x: Any?, y: Double?, f: () -> Unit) {
        if ((num((CONFIG.VIEW["y"] as Double?)) <= 0.0)) {
            f()
            return
        }
        val k: Double = CONFIG.folkZoom()
        ctx.save()
        ctx.translate(num(x), CONFIG.lift(y))
        ctx.scale(k, k)
        ctx.translate((-num(x)), (-num(y)))
        f()
        ctx.restore()
    }

    fun desk(ctx: Ctx, f: () -> Unit) {
        if ((num((CONFIG.VIEW["y"] as Double?)) <= 0.0)) {
            f()
            return
        }
        ctx.save()
        ctx.translate(0.0, CONFIG.deskY())
        ctx.scale(1.0, CONFIG.deskZoom())
        ctx.translate(0.0, (-CONFIG.DESK))
        CONFIG.tall = CONFIG.deskZoom()
        f()
        CONFIG.tall = 1.0
        ctx.restore()
    }

    fun keep(ctx: Ctx, x: Any?, y: Double?, f: () -> Unit) {
        val t: Double = CONFIG.tall
        val k: Double = (1.0 + ((t - 1.0) * 0.6))
        CONFIG.tall = 1.0
        ctx.save()
        ctx.translate(num(x), num(y))
        ctx.scale(k, (k / t))
        ctx.translate((-num(x)), (-num(y)))
        f()
        ctx.restore()
        CONFIG.tall = t
    }

    fun cover(ctx: Ctx, cy: Double, f: () -> Unit) {
        val _t127 = CONFIG.VIEW
        val x: Any? = _t127["x"]
        val y: Double? = (_t127["y"] as Double?)
        if (((num(y) > 0.0) && (cy == 150.0))) {
            val q: Double = ((CONFIG.deskY() + num(y)) / CONFIG.DESK)
            ctx.save()
            ctx.translate((CONFIG.W / 2.0), CONFIG.deskY())
            ctx.scale(q, q)
            ctx.translate(((-CONFIG.W) / 2.0), (-CONFIG.DESK))
            f()
            ctx.restore()
            return
        }
        val k: Double = maxOf((1.0 + ((2.0 * num(x)) / CONFIG.W)), ((cy + num(y)) / cy))
        ctx.save()
        if ((k > 1.0)) {
            ctx.translate((CONFIG.W / 2.0), cy)
            ctx.scale(k, k)
            ctx.translate(((-CONFIG.W) / 2.0), (-cy))
        }
        f()
        ctx.restore()
    }

    fun shop(): Obj {
        return ((CONFIG.SHOPS[str((Save.data["shop"] as String?))] as Obj?) ?: CONFIG.SHOPS.o("beach"))
    }

    fun buildStations(s: Obj, custom: Boolean): Arr {
        val L: Obj = s.o("layout")
        val withBar: Boolean = (!(!(truthy((s.o("bar")["gives"] as String?)))) || custom)
        val cw: Double = (if (withBar) 470.0 else 940.0)
        val n: Double = (if (withBar) 4.0 else 6.0)
        val cx: Double = (if ((withBar && !L.b("cookLeft"))) 480.0 else 10.0)
        val cook: Obj = merged(obj("kind" to "cook"), s.o("cook"), obj("x" to cx, "y" to 382.0, "w" to cw, "h" to 152.0, "slots" to gen(n) { _, _i ->
            val i = num(_i)
            arr(floor((cx + (((i + 0.5) * cw) / n)) + 0.5), 471.0)
        }))
        val D: Obj? = CONFIG.DRINKS_STATION
        val dx: Double = (L.d("drinks") - num(D!!["x"]))
        val shift: (Arr?) -> Arr = { a_: Arr? ->
            var a: Arr? = a_
            a!!.map { _t134, _ ->
                val _t135 = (_t134 as Arr)
                val x: Double = _t135.d(0)
                val y: Double = _t135.d(1)
                val f: String? = (_t135[2] as String?)
                arr((x + dx), y, f)
            }
        }
        val fl: Arr = CONFIG.flavorList()
        val taps: Arr? = (if ((fl.len == 3.0)) (D!!["hardSlots"] as Arr?) else (D!!["slots"] as Arr?)!!.map { _t154, _i ->
            val _t155 = (_t154 as Arr)
            val x: Double = _t155.d(0)
            val y: Double = _t155.d(1)
            val f: String? = (_t155[2] as String?)
            val i = num(_i)
            arr(x, y, (fl[i] as String?).let { _t159 -> if (truthy(_t159)) _t159 else f })
        })
        val drinks: Obj = merged(D, obj("x" to L.d("drinks"), "slots" to shift(taps)))
        val list: Arr = arr(cook, drinks, merged(CONFIG.TRASH_STATION, obj("x" to L.d("trash"))))
        if (withBar) {
            list.splice(1.0, 0.0, merged(obj("id" to "bar", "kind" to "source"), s.o("bar"), obj("x" to (if (L.b("cookLeft")) 488.0 else 10.0), "y" to 382.0, "w" to 462.0, "h" to 152.0)))
        }
        return list
    }

    fun useShop(id: String?) {
        val s: Obj = ((CONFIG.SHOPS[str(id)] as Obj?) ?: CONFIG.SHOPS.o("beach"))
        CONFIG.FOODS = obj(str(s["main"]) to s["food"], "soda" to obj("name" to "Neon soda", "value" to 4.0))
        CONFIG.TOPPINGS = (if (CONFIG.customOrders()) cutAny(s["toppings"], 0.0, CONFIG.diff().d("toppings")) else s["toppings"])
        CONFIG.STATIONS = CONFIG.buildStations(s, CONFIG.customOrders())
        CONFIG.RACKS = obj("soda" to merged(CONFIG.SODA_RACK, obj("x" to s.o("layout").d("rack"))))
        CONFIG.PLATE_X = s.o("layout").d("plates")
        CONFIG.THEME = s.o("layout")["theme"]
        CONFIG.MENU = arr(s["main"], "soda")
    }

    fun reheatWord(): String {
        return (obj("icecream" to "CHILL", "sushi" to "FRESHEN")[str((Save.data["shop"] as String?))] as String?).let { _t161 -> if (truthy(_t161)) _t161!! else "REHEAT" }
    }

    fun coldBox(): String {
        return (obj("icecream" to "FREEZER", "sushi" to "FRIDGE")[str((Save.data["shop"] as String?))] as String?).let { _t163 -> if (truthy(_t163)) _t163!! else "" }
    }

    fun keeper(): String {
        return CONFIG.coldBox().let { _t165 -> if (truthy(_t165)) _t165 else "WARMER" }
    }

    fun ruinKind(): String {
        return (if (((Save.data["shop"] as String?) == "icecream")) "melt" else (if (arr("ramen", "sushi", "pho", "dumpling").has((Save.data["shop"] as String?))) "soggy" else "burn"))
    }

    fun ruin(): Obj? {
        return (CONFIG.RUIN[CONFIG.ruinKind()] as Obj?)
    }

    fun shopOrder(id: String?): Double {
        return CONFIG.SHOPS.keys().indexOf(id)
    }

    fun servedCold(): Boolean {
        return arr("icecream", "sushi").has((Save.data["shop"] as String?))
    }

    fun shopUpgrades(): Arr {
        val su: Obj = ((CONFIG.SHOP_UPGRADES[str((Save.data["shop"] as String?))] as Obj?) ?: CONFIG.SHOP_UPGRADES.o("beach"))
        val _t166 = ((CONFIG.WARMER_UPGRADES[str((Save.data["shop"] as String?))] as Arr?) ?: CONFIG.WARMER_UPGRADES.a("beach"))
        val keep: String = _t166.s(0)
        val bin: String = _t166.s(1)
        val names: Obj = merged(su.o("names"), obj("keepwarm" to arr(keep, (if (truthy(CONFIG.coldBox())) "${(if ((CONFIG.coldBox() == "FREEZER")) "Freezer" else "Fridge")} food stays fresh longer" else CONFIG.UPGRADES.o("keepwarm").s("desc"))), "autobin" to arr(bin, CONFIG.UPGRADES.o("autobin").s("desc")), "server" to arr((CONFIG.SERVER_UPGRADES[str((Save.data["shop"] as String?))] as String?).let { _t182 -> if (truthy(_t182)) _t182!! else CONFIG.UPGRADES.o("server").s("name") }, CONFIG.UPGRADES.o("server").s("desc")), "chef" to arr((CONFIG.CHEF_UPGRADES[str((Save.data["shop"] as String?))] as String?).let { _t186 -> if (truthy(_t186)) _t186!! else CONFIG.UPGRADES.o("chef").s("name") }, CONFIG.UPGRADES.o("chef").s("desc")), "pay" to arr((CONFIG.PAY_UPGRADES[str((Save.data["shop"] as String?))] as String?).let { _t190 -> if (truthy(_t190)) _t190!! else CONFIG.UPGRADES.o("pay").s("name") }, CONFIG.UPGRADES.o("pay").s("desc"))))
        val all: Arr = CONFIG.UPGRADES.entries().map { _t193, _ ->
            val _t194 = (_t193 as Arr)
            val k: String = _t194.s(0)
            val u: Obj = _t194.o(1)
            arr(k, merged(u, obj("name" to ((names[k] as Arr?)!![0] as String?), "desc" to ((names[k] as Arr?)!![1] as String?), "costs" to u.a("costs").map { _c, _ ->
                val c = num(_c)
                (floor(((c * su.d("costMult")) / 5.0) + 0.5) * 5.0)
            })))
        }
        return all.filter { _t195, _ ->
            val _t196 = (_t195 as Arr)
            val u: Obj = _t196.o(1)
            !(truthy((u["not"] as String?)))
        }.concat(arr(arr((su.o("special")["key"] as String?), su.o("special")))).concat(all.filter { _t197, _ ->
            val _t198 = (_t197 as Arr)
            val u: Obj = _t198.o(1)
            truthy((u["not"] as String?))
        })
    }

    fun barred(key: String?): Boolean {
        return !(!(((((CONFIG.UPGRADES[str(key)] as Obj?) != null) && truthy(((CONFIG.UPGRADES[str(key)] as Obj?)!!["not"] as String?))) && (Save.upg(((CONFIG.UPGRADES[str(key)] as Obj?)!!["not"] as String?)) > 0.0))))
    }
}
