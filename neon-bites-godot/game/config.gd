# Made by tools/convert.js from the game code. Change the game there, not here.
class_name CONFIG
extends RefCounted

static var W
static var H
static var CURRENCY
static var EARN
static var starsAt
static var INTRO
static var CUSTOMER_X
static var DIFFICULTY
static var SPAWN_DELAY
static var COMBO_WINDOW
static var COMBO_STEP
static var COMBO_MAX
static var HEAT_PER_SERVE
static var HEAT_FAST_BONUS
static var HEAT_BURN_PENALTY
static var HEAT_LEAVE_PENALTY
static var FEVER_TIME
static var FOODS
static var STATIONS
static var TOPPINGS
static var FLAVORS
static var PLATE_Y
static var PLATE_AREA_W
static var RACKS
static var BASE_PLATES
static var UPGRADES
static var WARMER
static var COLORS
static var SHOPS
static var VIEW
static var BAR
static var DESK
static var tall
static var DRINKS_STATION
static var TRASH_STATION
static var SODA_RACK
static var PLATE_X
static var SHOP_UPGRADES
static var WARMER_UPGRADES
static var PAY_UPGRADES
static var SERVER_UPGRADES
static var CHEF_UPGRADES
static var RUIN
static var T
static var layouts
static var DESC
static var KEYS
static var OWN
static var POTS
static var MAP
static var RUSH
static var GULL
static var THEME
static var MENU

static func setup():
	pass
	W = 960.0
	H = 540.0
	CURRENCY = "¤"
	EARN = 0.5
	starsAt = [1.0, 1.75, 2.75]
	INTRO = 2.6
	CUSTOMER_X = {"3": [190.0, 480.0, 770.0], "4": [125.0, 362.0, 598.0, 835.0], "5": [96.0, 288.0, 480.0, 672.0, 864.0]}
	DIFFICULTY = {"easy": {"label": "EASY", "patience": 1.5, "burn": 1.6, "target": 0.7, "pay": 1.0, "time": 150.0, "customers": 3.0, "toppings": 0.0, "flavors": 0.0}, "normal": {"label": "MEDIUM", "patience": 1.0, "burn": 1.0, "target": 1.0, "pay": 1.1, "time": 120.0, "customers": 4.0, "toppings": 2.0, "flavors": 2.0}, "hard": {"label": "HARD", "patience": 0.75, "burn": 0.7, "target": 1.3, "pay": 1.25, "time": 100.0, "customers": 5.0, "toppings": 3.0, "flavors": 3.0}}
	SPAWN_DELAY = [1.2, 3.0]
	COMBO_WINDOW = 6.0
	COMBO_STEP = 0.1
	COMBO_MAX = 1.8
	HEAT_PER_SERVE = 18.0
	HEAT_FAST_BONUS = 12.0
	HEAT_BURN_PENALTY = 30.0
	HEAT_LEAVE_PENALTY = 15.0
	FEVER_TIME = 10.0
	FOODS = {"burger": {"name": "Smash burger", "value": 9.0}, "fries": {"name": "Loaded fries", "value": 6.0}, "soda": {"name": "Neon soda", "value": 4.0}}
	STATIONS = [{"id": "grill", "kind": "cook", "label": "GRILL", "x": 10.0, "y": 382.0, "w": 340.0, "h": 152.0, "color": "#ff5a36", "slots": [[70.0, 471.0], [180.0, 471.0], [290.0, 471.0]], "produces": "patty", "cookTime": 4.0, "burnTime": 5.0, "twist": "flip", "flipWindow": 3.0}, {"id": "fryer", "kind": "cook", "label": "FRYER", "x": 358.0, "y": 382.0, "w": 250.0, "h": 152.0, "color": "#f2a900", "slots": [[426.0, 471.0], [540.0, 471.0]], "produces": "fries", "cookTime": 3.5, "burnTime": 6.0, "twist": null}, {"id": "buns", "kind": "source", "label": "BURGER BAR", "x": 616.0, "y": 382.0, "w": 334.0, "h": 152.0, "color": "#e8822a", "gives": "bun"}, {"id": "drinks", "kind": "cook", "label": "DRINKS", "x": 458.0, "y": 262.0, "w": 186.0, "h": 114.0, "color": "#d81e1e", "r": 26.0, "slots": [[510.0, 340.0, "cola"], [592.0, 340.0, "cola"]], "hardSlots": [[492.0, 340.0, "cola"], [551.0, 340.0, "orange"], [610.0, 340.0, "lemon"]], "produces": "soda", "cookTime": 2.2, "burnTime": INF, "twist": "autorefill"}, {"id": "trash", "kind": "trash", "label": "TRASH", "x": 804.0, "y": 262.0, "w": 146.0, "h": 114.0, "color": "#3a9a4a"}]
	TOPPINGS = ["cheese", "lettuce", "tomato"]
	FLAVORS = {"cola": {"name": "Cola", "color": "#7a2e0e", "dark": "#3a1004"}, "orange": {"name": "Orange", "color": "#ff9a1a", "dark": "#d9620a"}, "lemon": {"name": "Lemonade", "color": "#fff07a", "dark": "#e8c62a"}}
	PLATE_Y = 300.0
	PLATE_AREA_W = 320.0
	RACKS = {"fries": {"x": 324.0, "y": 262.0, "w": 130.0, "h": 114.0, "cups": 3.0, "item": "fries", "label": "FRIES", "color": "#f2a900"}, "soda": {"x": 648.0, "y": 262.0, "w": 152.0, "h": 114.0, "cups": 3.0, "item": "soda", "label": "DRINKS", "color": "#d81e1e"}}
	BASE_PLATES = 2.0
	UPGRADES = {"speed": {"name": "Turbo burners", "desc": "Everything cooks faster", "costs": [80.0, 180.0, 320.0], "mult": [1.0, 0.8, 0.65, 0.5]}, "plates": {"name": "Extra plate", "desc": "Assemble more at once", "costs": [100.0, 240.0]}, "value": {"name": "Premium menu", "desc": "Every item sells for more", "costs": [120.0, 260.0, 440.0]}, "refill": {"name": "Auto-refill", "desc": "Drink machine restarts itself", "costs": [160.0]}, "patience": {"name": "Comfy benches", "desc": "Customers wait 15% longer", "costs": [140.0, 300.0, 520.0], "mult": [1.0, 1.15, 1.3, 1.45]}, "tips": {"name": "Tip jar", "desc": "Happy customers tip more", "costs": [120.0, 280.0, 480.0]}, "nonstick": {"name": "Non-stick pans", "desc": "Food takes longer to burn", "costs": [140.0, 320.0], "mult": [1.0, 1.35, 1.7]}, "fever": {"name": "Party lights", "desc": "Fever (Double Tips) lasts +4s", "costs": [180.0, 400.0]}, "keepwarm": {"name": "Better warmer", "desc": "Warmer food lasts longer", "costs": [100.0, 220.0, 380.0], "mult": [1.0, 1.4, 1.8, 2.2]}, "autobin": {"name": "Auto-bin", "desc": "Spoiled food bins itself", "costs": [200.0]}, "server": {"name": "Auto server", "desc": "Slowly serves ready food", "costs": [400.0, 900.0, 1600.0], "every": [0.0, 9.0, 7.0, 5.0], "not": "chef"}, "chef": {"name": "Auto cook", "desc": "Slowly cooks the orders", "costs": [400.0, 900.0, 1600.0], "every": [0.0, 9.0, 7.0, 5.0], "not": "server"}, "pay": {"name": "Famous chef", "desc": "Customers pay 5% more", "costs": [180.0, 360.0, 640.0, 1040.0, 1600.0], "mult": [1.0, 1.05, 1.1, 1.15, 1.2, 1.25]}}
	WARMER = {"fresh": 18.0, "cold": 9.0, "reheat": 1.8, "again": 9.0, "box": 1.5}
	COLORS = {"pink": "#ff2e88", "cyan": "#22e4ff", "yellow": "#ffe14d", "green": "#39ff88", "red": "#ff3b3b", "white": "#ffffff", "ink": "#0b0418", "steel": "#3a3355"}
	SHOPS = {"beach": {"layout": {"theme": "steel", "cookLeft": true, "plates": 0.0, "drinks": 458.0, "rack": 648.0, "trash": 804.0}, "name": "Bun Intended", "tagline": "build burgers bun-by-bun by the sea", "cost": 3200.0, "difficulty": "MEDIUM", "color": "#ff9a1a", "icon": "burger", "tint": null, "main": "burger", "food": {"name": "Smash burger", "value": 12.0}, "toppings": ["cheese", "lettuce", "tomato"], "cook": {"id": "grill", "label": "GRILL", "color": "#ff5a36", "produces": "patty", "cookTime": 4.0, "burnTime": 5.0, "twist": "flip", "flipWindow": 3.0}, "bar": {"label": "BURGER BAR", "color": "#e8822a", "gives": "bun"}}, "pizza": {"layout": {"theme": "stone", "cookLeft": false, "plates": 506.0, "drinks": 10.0, "rack": 200.0, "trash": 356.0}, "name": "Slice Slice Baby", "tagline": "wood-fired pizza on the pier", "cost": 2200.0, "difficulty": "MEDIUM", "color": "#e8262a", "icon": "pizza", "tint": "rgba(255,120,40,.18)", "main": "pizza", "food": {"name": "Pizza", "value": 11.0}, "toppings": ["pepperoni", "mushroom", "olive"], "cook": {"id": "oven", "base": "oven", "label": "PIZZA OVEN", "color": "#c0392b", "produces": "pizza", "cookTime": 4.5, "burnTime": 5.0, "twist": "flip", "flipWindow": 3.0, "flipLabel": "TURN!"}, "bar": {"label": "PIZZA TOPPINGS", "color": "#c0392b"}}, "taco": {"layout": {"theme": "tile", "cookLeft": true, "plates": 196.0, "drinks": 10.0, "rack": 650.0, "trash": 806.0}, "name": "Taco 'Bout It", "tagline": "spicy tacos on the cliffs", "cost": 4500.0, "difficulty": "HARD", "color": "#2fbf6a", "icon": "taco", "tint": "rgba(255,60,140,.14)", "foodShare": 0.8, "main": "taco", "food": {"name": "Street taco", "value": 13.0}, "toppings": ["salsa", "guac", "sourcream"], "cook": {"id": "plancha", "base": "grill", "label": "TACO GRILL", "color": "#ff5a36", "produces": "taco", "cookTime": 3.8, "burnTime": 4.5, "twist": "flip", "flipWindow": 2.6}, "bar": {"label": "TACO TOPPINGS", "color": "#2fbf6a"}}, "ramen": {"layout": {"theme": "wood", "cookLeft": false, "plates": 316.0, "drinks": 764.0, "rack": 10.0, "trash": 166.0}, "name": "Oodles of Noodles", "tagline": "midnight noodles in the harbour", "cost": 6000.0, "difficulty": "HARD", "color": "#ff2e88", "icon": "ramen", "tint": "rgba(80,40,160,.22)", "main": "ramen", "food": {"name": "Midnight ramen", "value": 14.0}, "toppings": ["egg", "nori", "pork"], "cook": {"id": "ramen", "base": "pot", "label": "RAMEN POT", "color": "#ff2e88", "r": 42.0, "produces": "ramen", "cookTime": 5.0, "burnTime": 8.0, "twist": "stir", "stirAt": 0.4, "stirWindow": 2.5, "burntLabel": "SOGGY", "startLabel": "BOIL", "wet": true}, "bar": {"label": "RAMEN TOPPINGS", "color": "#ff2e88"}}, "hotdog": {"layout": {"theme": "steel", "cookLeft": true, "plates": 506.0, "drinks": 10.0, "rack": 200.0, "trash": 356.0}, "name": "Top Dog", "tagline": "snappy dogs by the boats", "cost": 0.0, "difficulty": "EASY", "color": "#e8402a", "icon": "hotdog", "tint": "rgba(255,200,60,.14)", "main": "hotdog", "food": {"name": "Hot dog", "value": 9.0}, "toppings": ["ketchup", "mustard", "onion"], "cook": {"id": "roller", "base": "grill", "label": "HOT DOG GRILL", "color": "#e8402a", "produces": "hotdog", "cookTime": 3.0, "burnTime": 6.5, "twist": "flip", "flipWindow": 3.8, "flipLabel": "ROLL!"}, "bar": {"label": "SAUCE BAR", "color": "#e8a01a"}}, "donut": {"layout": {"theme": "tile", "cookLeft": false, "plates": 0.0, "drinks": 458.0, "rack": 648.0, "trash": 804.0}, "name": "Glaze of Glory", "tagline": "glazed rings on the boardwalk", "cost": 1200.0, "difficulty": "EASY", "color": "#ff7ac0", "icon": "donut", "tint": "rgba(255,120,200,.16)", "main": "donut", "food": {"name": "Donut", "value": 10.0}, "toppings": ["chocolate", "pinkglaze", "sprinkles"], "cook": {"id": "donutfryer", "base": "fryer", "label": "DONUT FRYER", "color": "#ff7ac0", "produces": "donut", "cookTime": 3.2, "burnTime": 5.8, "twist": "flip", "flipWindow": 3.4}, "bar": {"label": "GLAZE BAR", "color": "#ff7ac0"}}, "sushi": {"layout": {"theme": "wood", "cookLeft": true, "plates": 196.0, "drinks": 10.0, "rack": 650.0, "trash": 806.0}, "name": "How We Roll", "tagline": "fresh rolls on the water", "cost": 7500.0, "difficulty": "EXPERT", "color": "#2fb8c8", "icon": "sushi", "tint": "rgba(40,120,200,.18)", "main": "sushi", "food": {"name": "Sushi roll", "value": 16.0}, "toppings": ["salmon", "avocado", "roe"], "cook": {"id": "ricepot", "base": "pot", "r": 42.0, "label": "SUSHI RICE", "color": "#2fb8c8", "produces": "sushi", "cookTime": 4.6, "burnTime": 7.0, "twist": "stir", "stirAt": 0.45, "stirWindow": 2.2, "burntLabel": "MUSHY", "startLabel": "COOK", "wet": true}, "bar": {"label": "FISH BAR", "color": "#2fb8c8"}}}
	VIEW = {"x": 0.0, "y": 0.0, "MAX_X": 200.0, "MAX_Y": 100.0}
	BAR = 49.0
	DESK = 258.0
	tall = 1.0
	var _t2 = func(s, _p1):
		return (s.get("id") == "drinks")
	DRINKS_STATION = G.find(STATIONS, _t2)
	var _t4 = func(s_2, _p3):
		return (s_2.get("id") == "trash")
	TRASH_STATION = G.find(STATIONS, _t4)
	PLATE_AREA_W = 302.0
	SODA_RACK = RACKS.get("soda")
	RACKS = {"soda": SODA_RACK}
	PLATE_X = 0.0
	SHOP_UPGRADES = {"beach": {"special": {"key": "autoflip", "name": "★ Robo spatula", "desc": "Burgers flip themselves", "costs": [1300.0]}, "costMult": 1.8, "names": {"speed": ["Turbo grill", "Patties cook faster"], "plates": ["Extra burger tray", "Build more burgers at once"], "value": ["Angus beef", "Every item sells for more"], "refill": ["Soda fountain", "Drink machine restarts itself"], "patience": ["Beach umbrellas", "Customers wait 15% longer"], "tips": ["Surf-shack tip jar", "Happy customers tip more"], "nonstick": ["Cast-iron griddle", "Patties take longer to burn"], "fever": ["Beach party speakers", "Fever lasts +4s"]}}, "pizza": {"special": {"key": "autopeel", "name": "★ Pizza peel", "desc": "Pizzas hop onto the plates", "costs": [1200.0]}, "costMult": 1.5, "names": {"speed": ["Hotter wood fire", "Pizzas bake faster"], "plates": ["Extra pizza board", "Hold more pizzas at once"], "value": ["Buffalo mozzarella", "Every item sells for more"], "refill": ["Italian soda tap", "Drink machine restarts itself"], "patience": ["Pier deck chairs", "Customers wait 15% longer"], "tips": ["Accordion player", "Happy customers tip more"], "nonstick": ["Stone baking floor", "Pizzas take longer to burn"], "fever": ["Pier fairy lights", "Fever lasts +4s"]}}, "taco": {"special": {"key": "combo", "name": "★ Fiesta combo", "desc": "Combos grow 50% faster", "costs": [900.0, 1400.0]}, "costMult": 2.1, "names": {"speed": ["Comal upgrade", "Tacos cook faster"], "plates": ["Extra taco rack", "Hold more tacos at once"], "value": ["Fresh corn tortillas", "Every item sells for more"], "refill": ["Agua fresca jug", "Drink machine restarts itself"], "patience": ["Shady cliff tables", "Customers wait 15% longer"], "tips": ["Mariachi band", "Happy customers tip more"], "nonstick": ["Seasoned plancha", "Tacos take longer to burn"], "fever": ["Fiesta piñatas", "Fever lasts +4s"]}}, "ramen": {"special": {"key": "autostir", "name": "★ Noodle robot", "desc": "Pots stir themselves", "costs": [1500.0]}, "costMult": 2.4, "names": {"speed": ["Pressure pot", "Ramen boils faster"], "plates": ["Extra bowl stand", "Hold more bowls at once"], "value": ["Rich tonkotsu broth", "Every item sells for more"], "refill": ["Ramune cooler", "Drink machine restarts itself"], "patience": ["Warm noren curtains", "Customers wait 15% longer"], "tips": ["Lucky cat", "Happy customers tip more"], "nonstick": ["Slow simmer burner", "Noodles go soggy slower"], "fever": ["Paper lanterns", "Fever lasts +4s"]}}}
	G.o_assign(SHOP_UPGRADES, {"hotdog": {"special": {"key": "autoflip", "name": "★ Roller grill", "desc": "Hot dogs turn themselves", "costs": [800.0]}, "costMult": 1.0, "names": {"speed": ["Hotter rollers", "Hot dogs cook faster"], "plates": ["Extra bun tray", "Hold more hot dogs at once"], "value": ["Gourmet franks", "Every item sells for more"], "refill": ["Lemonade barrel", "Drink machine restarts itself"], "patience": ["Dockside benches", "Customers wait 15% longer"], "tips": ["Sea shanty singer", "Happy customers tip more"], "nonstick": ["Steel rollers", "Hot dogs take longer to burn"], "fever": ["Ship horns", "Fever lasts +4s"]}}, "donut": {"special": {"key": "autopeel", "name": "★ Donut conveyor", "desc": "Donuts hop onto the plates", "costs": [1000.0]}, "costMult": 1.2, "names": {"speed": ["Bigger fryer", "Donuts fry faster"], "plates": ["Extra display tray", "Hold more donuts at once"], "value": ["Fancy flour", "Every item sells for more"], "refill": ["Milkshake machine", "Drink machine restarts itself"], "patience": ["Cosy booths", "Customers wait 15% longer"], "tips": ["Free coffee refills", "Happy customers tip more"], "nonstick": ["Thermo fryer", "Donuts take longer to burn"], "fever": ["Disco ball", "Fever lasts +4s"]}}, "sushi": {"special": {"key": "autostir", "name": "★ Rice robot", "desc": "Rice stirs itself", "costs": [1600.0]}, "costMult": 2.8, "names": {"speed": ["Fast rice cooker", "Rice cooks faster"], "plates": ["Extra sushi boat", "Hold more rolls at once"], "value": ["Premium fish", "Every item sells for more"], "refill": ["Green tea urn", "Drink machine restarts itself"], "patience": ["Tatami mats", "Customers wait 15% longer"], "tips": ["Zen garden", "Happy customers tip more"], "nonstick": ["Wooden hangiri", "Rice goes mushy slower"], "fever": ["Taiko drums", "Fever lasts +4s"]}}})
	WARMER_UPGRADES = {"hotdog": ["Steamy bun box", "Hungry seagull"], "donut": ["Glass donut dome", "Crumb sweeper"], "pizza": ["Insulated pizza box", "Leftovers chute"], "beach": ["Foil burger wraps", "Beach clean-up bot"], "taco": ["Tortilla blanket", "Cactus compactor"], "ramen": ["Lidded bowls", "Alley cat"], "sushi": ["Fresh wasabi leaves", "Pelican pal"], "crepe": ["Warm crêpe cloche", "Tidy pigeon"], "waffle": ["Waffle cosy", "Wagon waste chute"], "kebab": ["Thick foil wraps", "Pop-up bin"], "dumpling": ["Double bamboo lids", "Harbour otter"], "pho": ["Clay bowl covers", "Compost robot"], "curry": ["Copper tiffin tins", "Clever crow"], "fishchips": ["Newspaper wraps", "Greedy gull"], "bbq": ["Butcher paper wrap", "Bin raccoon"], "paella": ["Heavy pan lids", "Plaza sweeper"], "icecream": ["Frosty dome", "Melt drain"]}
	PAY_UPGRADES = {"hotdog": "Secret mustard", "donut": "Golden sprinkles", "pizza": "Nonna's recipe", "beach": "Famous burger sauce", "taco": "Abuela's salsa", "ramen": "Master broth", "sushi": "Sushi master", "crepe": "French flair", "waffle": "Royal waffles", "kebab": "Secret spice mix", "dumpling": "Grandma's folds", "pho": "Family recipe", "curry": "Rare saffron", "fishchips": "Catch of the day", "bbq": "Prize-winning rub", "paella": "Seafood deluxe", "icecream": "Gelato award"}
	SERVER_UPGRADES = {"hotdog": "Trained sea lion", "donut": "Roller-skate waiter", "pizza": "Cousin Luigi", "beach": "Surfing waiter", "taco": "Helpful burro", "ramen": "Noodle ninja", "sushi": "Sushi belt", "crepe": "Polite garçon", "waffle": "Puppy on wheels", "kebab": "Serving drone", "dumpling": "Panda porter", "pho": "Bicycle waiter", "curry": "Tiffin runner", "fishchips": "Old sea captain", "bbq": "Rodeo waiter", "paella": "Dancing waiter", "icecream": "Penguin waiter"}
	CHEF_UPGRADES = {"hotdog": "Parrot cook", "donut": "Night baker", "pizza": "Nonna Rosa", "beach": "Crab with a spatula", "taco": "Cactus cook", "ramen": "Broth robot", "sushi": "Octopus chef", "crepe": "Crêpe machine", "waffle": "Waffle robot", "kebab": "Grill robot", "dumpling": "Panda cook", "pho": "Heron cook", "curry": "Elephant cook", "fishchips": "Otter at the fryer", "bbq": "Bear pitmaster", "paella": "Paella robot", "icecream": "Polar bear"}
	RUIN = {"burn": {"verb": "burns", "task": "Burn nothing at all", "turbo": "Everything cooks much faster. And burns faster!", "name": "It smells burnt", "count": "smelled something burnt", "short": "Don't let it burn", "how": "Take food off in time, and tap burnt food to clear it away.", "combo": "Burning food breaks your combo, so keep an eye on what is cooking.", "clear": "Customers can smell burnt food. Tap it to clear it away before you serve!"}, "melt": {"verb": "melts", "task": "Let nothing melt", "turbo": "Ice cream is ready much faster. And melts faster!", "name": "They see melted ice cream", "count": "saw melted ice cream", "short": "Don't let it melt", "how": "Take ice cream out in time, and tap melted ice cream to clear it away.", "combo": "Melted ice cream breaks your combo, so keep an eye on the machine.", "clear": "Customers do not like a sticky mess. Tap melted ice cream to clear it away before you serve!"}, "soggy": {"verb": "goes soggy", "task": "Let nothing go soggy", "turbo": "Everything cooks much faster. And goes soggy faster!", "name": "They see overcooked food", "count": "saw overcooked food", "short": "Don't overcook it", "how": "Take food out in time, and tap soggy food to clear it away.", "combo": "Overcooked food breaks your combo, so keep an eye on the pots.", "clear": "Customers notice overcooked food. Tap it to clear it away before you serve!"}}
	T = [["crepe", "The Great Escrêpe", "paper-thin crêpes on the promenade", 9000.0, "EXPERT", "Crêpe", 18.0, "grill", "flip", "CRÊPE PAN", ["strawberry", "banana", "chocsauce"], 3.4, 4.2, 2.4, "#ff8a5a", "stone", "Crêpe robot", ["Wider crêpe pan", "Extra crêpe plate", "French butter", "Citron pressé tap", "Café chairs", "Street accordion", "Seasoned pan", "Fairy-light awning"]], ["waffle", "Waffley Good", "golden waffles by the lighthouse", 10500.0, "EXPERT", "Waffle", 19.0, "oven", "flip", "WAFFLE IRON", ["berries", "cream", "syrup"], 3.8, 4.0, 2.3, "#e8a01a", "tile", "Auto-flip iron", ["Double waffle iron", "Extra waffle tray", "Belgian batter", "Hot cocoa tap", "Wagon parasols", "Lighthouse view", "Non-stick iron", "Waffle party horns"]], ["kebab", "Skewer Crew", "sizzling skewers on the seafront", 12000.0, "EXPERT", "Kebab wrap", 20.0, "grill", "flip", "KEBAB GRILL", ["onion", "tomato", "chilli"], 3.6, 3.8, 2.2, "#c8402a", "steel", "Rotisserie spit", ["Charcoal booster", "Extra wrap board", "Marinated lamb", "Ayran fridge", "Seafront stools", "Saz player", "Steel skewers", "Neon kebab sign"]], ["dumpling", "Steam Team", "steamed dumplings in the old harbour", 14000.0, "MASTER", "Dumplings", 21.0, "pot", "stir", "STEAMER", ["soy", "chillioil", "scallion"], 4.6, 6.0, 2.0, "#d84a3a", "wood", "Steam timer", ["Bamboo steamer stack", "Extra steamer basket", "Hand-pleated wrappers", "Jasmine tea urn", "Round tables", "Lucky red envelopes", "Gentle steam", "Dragon dance"]], ["pho", "Pho-nomenal", "fragrant noodle soup at sunset", 16000.0, "MASTER", "Pho", 22.0, "pot", "stir", "PHO POT", ["basil", "lime", "beef"], 5.0, 6.0, 1.9, "#3aa84a", "wood", "Broth robot", ["Big stock pot", "Extra bowl rack", "12-hour broth", "Iced coffee tap", "Plastic stools", "Street musician", "Low simmer", "Lantern string"]], ["curry", "Curry Up", "spicy curries on the boardwalk", 18500.0, "MASTER", "Curry", 24.0, "pot", "stir", "CURRY POT", ["naan", "coriander", "yogurt"], 5.2, 5.6, 1.8, "#e8a01a", "tile", "Masala mixer", ["Tandoor heat", "Extra thali tray", "Fresh spice blend", "Mango lassi tap", "Shady canopy", "Sitar player", "Heavy-base pot", "Festival lights"]], ["fishchips", "Oh My Cod", "proper fish & chips on the pier", 21000.0, "MASTER", "Fish & chips", 25.0, "fryer", "flip", "FISH FRYER", ["lemon", "peas", "tartar"], 4.0, 3.6, 1.9, "#2a7ac8", "steel", "Batter bot", ["Bigger fryer", "Extra paper wraps", "Line-caught cod", "Ginger beer tap", "Pier windbreaks", "Brass band", "Clean oil", "Seagull show"]], ["bbq", "Rib Ticklers", "slow-smoked ribs on the dunes", 24000.0, "LEGEND", "BBQ ribs", 27.0, "oven", "flip", "SMOKER", ["bbqsauce", "coleslaw", "pickle"], 4.6, 3.4, 1.8, "#8a3a1a", "wood", "Pit master", ["Hotter smoker", "Extra butcher board", "Hickory wood", "Sweet tea barrel", "Picnic benches", "Banjo player", "Low & slow", "Bonfire night"]], ["paella", "Paella Fella", "giant paella pans in the square", 27000.0, "LEGEND", "Paella", 29.0, "pot", "stir", "PAELLA PAN", ["shrimp", "mussel", "lemon"], 5.4, 5.0, 1.7, "#ffb000", "stone", "Saffron stirrer", ["Giant paella pan", "Extra serving dish", "Saffron rice", "Sangria-free punch", "Plaza umbrellas", "Flamenco guitar", "Thick-base pan", "Fiesta fireworks"]], ["icecream", "Scoop Dreams", "the finest scoops in the world", 30000.0, "LEGEND", "Sundae", 32.0, "fryer", "flip", "SOFT-SERVE", ["cherry", "chocsauce", "sprinkles"], 3.0, 2.8, 1.6, "#4ad0ff", "tile", "Swirl machine", ["Faster churner", "Extra cone holder", "Real vanilla", "Float fountain", "Palm-shade seats", "Ice cream jingle", "Colder swirl machine", "Island carnival"]]]
	layouts = [{"theme": "steel", "cookLeft": true, "plates": 0.0, "drinks": 458.0, "rack": 648.0, "trash": 804.0}, {"theme": "steel", "cookLeft": false, "plates": 506.0, "drinks": 10.0, "rack": 200.0, "trash": 356.0}, {"theme": "steel", "cookLeft": true, "plates": 196.0, "drinks": 10.0, "rack": 650.0, "trash": 806.0}, {"theme": "steel", "cookLeft": false, "plates": 316.0, "drinks": 764.0, "rack": 10.0, "trash": 166.0}]
	DESC = {"plates": "Hold more food at once", "value": "Every item sells for more", "refill": "Drink machine restarts itself", "patience": "Customers wait 15% longer", "tips": "Happy customers tip more", "fever": "Fever lasts +4s"}
	KEYS = ["speed", "plates", "value", "refill", "patience", "tips", "nonstick", "fever"]
	OWN = {"crepe": ["Crêpes cook faster", "Crêpes take longer to burn", "Crêpes flip themselves"], "waffle": ["Waffles bake faster", "Waffles take longer to burn", "Waffles flip themselves"], "kebab": ["Kebabs grill faster", "Kebabs take longer to burn", "Kebabs turn themselves"], "dumpling": ["Dumplings steam faster", "Dumplings go soggy slower", "Steamers shake themselves"], "pho": ["Pho boils faster", "Noodles go soggy slower", "Pots stir themselves"], "curry": ["Curry cooks faster", "Curry takes longer to burn", "Pots stir themselves"], "fishchips": ["Fish fries faster", "Fish takes longer to burn", "Fish flips itself"], "bbq": ["Ribs smoke faster", "Ribs take longer to burn", "Ribs baste themselves"], "paella": ["Paella cooks faster", "Paella takes longer to burn", "Pans stir themselves"], "icecream": ["Makes ice cream faster", "Ice cream melts slower", "Ice cream swirls itself"]}
	POTS = {"dumpling": {"startLabel": "STEAM", "stirLabel": "SHAKE!", "stirred": "SHAKEN!", "overLabel": "STUCK!", "burntLabel": "SOGGY"}, "pho": {"startLabel": "BOIL", "burntLabel": "SOGGY", "wet": true}, "curry": {"startLabel": "COOK", "burntLabel": "BURNT"}, "paella": {"startLabel": "COOK", "overLabel": "STUCK!", "burntLabel": "BURNT"}}
	var _t7 = func(_t5, i):
		var id = G.at(_t5, 0)
		var name = G.at(_t5, 1)
		var tagline = G.at(_t5, 2)
		var cost = G.at(_t5, 3)
		var difficulty = G.at(_t5, 4)
		var food = G.at(_t5, 5)
		var value = G.at(_t5, 6)
		var base = G.at(_t5, 7)
		var twist = G.at(_t5, 8)
		var label = G.at(_t5, 9)
		var toppings = G.at(_t5, 10)
		var cookTime = G.at(_t5, 11)
		var burnTime = G.at(_t5, 12)
		var win = G.at(_t5, 13)
		var color = G.at(_t5, 14)
		var theme = G.at(_t5, 15)
		var special = G.at(_t5, 16)
		var ups = G.at(_t5, 17)
		var flipLabel = G.i({"kebab": "TURN!", "waffle": "FLIP!", "bbq": "BASTE!", "icecream": "SWIRL!", "fishchips": "FLIP!", "crepe": "FLIP!"}, id)
		G.si(SHOPS, id, {"layout": G.merged([G.i(layouts, fmod(i, 4.0)), {"theme": theme}]), "name": name, "tagline": tagline, "cost": cost, "difficulty": difficulty, "color": color, "icon": id, "tint": null, "main": id, "food": {"name": food, "value": value}, "toppings": toppings, "cook": G.merged([{"id": (G.s(id) + "cook"), "base": base, "label": label, "color": color, "produces": id, "cookTime": cookTime, "burnTime": burnTime, "twist": twist}, ({"flipWindow": win, "flipLabel": flipLabel} if (twist == "flip") else G.merged([{"r": 42.0, "stirAt": 0.4, "stirWindow": win}, G.i(POTS, id)])), ({"burntLabel": "MELTED"} if (id == "icecream") else ({"smoke": true, "startLabel": "SMOKE"} if (id == "bbq") else {}))]), "bar": {"label": "TOPPINGS", "color": color}})
		var _t6 = func(k, j):
			return [k, [G.i(ups, j), (G.i(G.i(OWN, id), 0.0) if (k == "speed") else (G.i(G.i(OWN, id), 1.0) if (k == "nonstick") else G.i(DESC, k)))]]
		G.si(SHOP_UPGRADES, id, {"special": ({"key": "autoflip", "name": ("★ " + G.s(special)), "desc": G.i(G.i(OWN, id), 2.0), "costs": [(floor(((cost / 6.0) / 10.0) + 0.5) * 10.0)]} if (twist == "flip") else {"key": "autostir", "name": ("★ " + G.s(special)), "desc": G.i(G.i(OWN, id), 2.0), "costs": [(floor(((cost / 6.0) / 10.0) + 0.5) * 10.0)]}), "costMult": (3.0 + ((i + 1.0) * 0.3)), "names": G.o_fromEntries(G.map(KEYS, _t6))})
	G.forEach(T, _t7)
	MAP = {"ZOOM": 0.8, "W": 2200.0, "H": 1520.0, "TW": 550.0, "TH": 350.0, "plots": {"hotdog": [2.0, 0.0], "donut": [4.0, 0.0], "pizza": [6.0, 0.0], "beach": [5.0, 1.0], "taco": [1.0, 1.0], "ramen": [0.0, 2.0], "sushi": [2.0, 2.0], "crepe": [6.0, 2.0], "waffle": [5.0, 3.0], "kebab": [3.0, 3.0], "dumpling": [0.0, 4.0], "pho": [4.0, 4.0], "curry": [6.0, 4.0], "fishchips": [7.0, 5.0], "bbq": [3.0, 5.0], "paella": [2.0, 6.0], "icecream": [4.0, 6.0]}}
	for _t8 in G.o_entries(MAP.get("plots")):
		var id_2 = G.at(_t8, 0)
		var _t9 = G.at(_t8, 1)
		var i_2 = G.at(_t9, 0)
		var j_2 = G.at(_t9, 1)
		G.i(SHOPS, id_2).map = {"x": ((330.0 + (240.0 * i_2)) * MAP.get("ZOOM")), "y": ((300.0 + (154.0 * j_2)) * MAP.get("ZOOM"))}
	for k_2 in ["W", "H", "TW", "TH"]:
		G.si(MAP, k_2, G.i(MAP, k_2) * MAP.get("ZOOM"))

static func targetFor(lvl = null):
	return (50.0 + ((lvl - 1.0) * 11.0))

static func starsFor(coins = null, target = null):
	var _t2 = func(k, _p1):
		return (coins >= (target * k))
	return G.n(G.filter(starsAt, _t2))

static func menuFor(_level = null):
	return MENU

static func maxItemsFor(lvl = null):
	return min(3.0, (1.0 + floor(((lvl + 1.0) / 2.0))))

static func patienceFor(lvl = null):
	return max(16.0, (30.0 - (lvl * 1.2)))

static func diff():
	return (G.i(DIFFICULTY, Save.data.get("difficulty")) if G.t(G.i(DIFFICULTY, Save.data.get("difficulty"))) else DIFFICULTY.get("normal"))

static func customOrders():
	return (diff().get("toppings") > 0.0)

static func flavorList():
	return G.slice(G.o_keys(FLAVORS), 0.0, diff().get("flavors"))

static func edgeX():
	return max(0.0, (VIEW.get("x") - 50.0))

static func fill(ctx = null):
	var _t1 = VIEW
	var x = _t1.get("x")
	var y = _t1.get("y")
	ctx.fillRect((-x), (-y), (W + (2.0 * x)), (H + (2.0 * y)))

static func barZoom():
	return (1.0 + (VIEW.get("y") * 0.0024))

static func folkZoom():
	return (1.0 + (VIEW.get("y") * 0.0039))

static func deskZoom():
	return (1.0 + (VIEW.get("y") * 0.0026))

static func deskY():
	return ((H + VIEW.get("y")) - ((H - DESK) * deskZoom()))

static func barEnd():
	return ((BAR * barZoom()) - VIEW.get("y"))

static func lift(y = null):
	var top = (BAR + 9.0)
	if (y >= DESK):
		return (deskY() + ((y - DESK) * deskZoom()))
	if (y >= top):
		return (deskY() - ((DESK - y) * folkZoom()))
	if (y <= BAR):
		return ((y * barZoom()) - VIEW.get("y"))
	var a = barEnd()
	var b = (deskY() - ((DESK - top) * folkZoom()))
	return (a + (((b - a) * (y - BAR)) / 9.0))

static func unlift(y = null):
	var top = (BAR + 9.0)
	var a = barEnd()
	var b = (deskY() - ((DESK - top) * folkZoom()))
	if (y >= deskY()):
		return (DESK + ((y - deskY()) / float(deskZoom())))
	if (y >= b):
		return (DESK - ((deskY() - y) / float(folkZoom())))
	if (y <= a):
		return ((y + VIEW.get("y")) / float(barZoom()))
	return (BAR + ((9.0 * (y - a)) / float(max(0.001, (b - a)))))

static func liftRect(r = null):
	return [G.i(r, 0.0), lift(G.i(r, 1.0)), G.i(r, 2.0), (lift((G.i(r, 1.0) + G.i(r, 3.0))) - lift(G.i(r, 1.0)))]

static func at(ctx = null, x = null, y = null, f = null):
	if (VIEW.get("y") <= 0.0):
		G.c(f, [])
		return
	var k = folkZoom()
	ctx.save()
	ctx.translate(x, lift(y))
	ctx.scale(k, k)
	ctx.translate((-x), (-y))
	G.c(f, [])
	ctx.restore()

static func desk(ctx = null, f = null):
	if (VIEW.get("y") <= 0.0):
		G.c(f, [])
		return
	ctx.save()
	ctx.translate(0.0, deskY())
	ctx.scale(1.0, deskZoom())
	ctx.translate(0.0, (-DESK))
	tall = deskZoom()
	G.c(f, [])
	tall = 1.0
	ctx.restore()

static func keep(ctx = null, x = null, y = null, f = null):
	var t = tall
	var k = (1.0 + ((t - 1.0) * 0.6))
	tall = 1.0
	ctx.save()
	ctx.translate(x, y)
	ctx.scale(k, (k / float(t)))
	ctx.translate((-x), (-y))
	G.c(f, [])
	ctx.restore()
	tall = t

static func cover(ctx = null, cy = null, f = null):
	var _t1 = VIEW
	var x = _t1.get("x")
	var y = _t1.get("y")
	if ((y > 0.0) and (cy == 150.0)):
		var q = ((deskY() + y) / float(DESK))
		ctx.save()
		ctx.translate((W / 2.0), deskY())
		ctx.scale(q, q)
		ctx.translate(((-W) / 2.0), (-DESK))
		G.c(f, [])
		ctx.restore()
		return
	var k = max((1.0 + ((2.0 * x) / float(W))), ((cy + y) / float(cy)))
	ctx.save()
	if (k > 1.0):
		ctx.translate((W / 2.0), cy)
		ctx.scale(k, k)
		ctx.translate(((-W) / 2.0), (-cy))
	G.c(f, [])
	ctx.restore()

static func shop():
	return (G.i(SHOPS, Save.data.get("shop")) if G.t(G.i(SHOPS, Save.data.get("shop"))) else SHOPS.get("beach"))

static func buildStations(s = null, custom = null):
	var L = s.get("layout")
	var withBar = ((not (not G.t(s.get("bar").get("gives")))) if (not (not G.t(s.get("bar").get("gives")))) else custom)
	var cw = (470.0 if G.t(withBar) else 940.0)
	var n = (4.0 if G.t(withBar) else 6.0)
	var cx = (480.0 if (G.t(withBar) and (not G.t(L.get("cookLeft")))) else 10.0)
	var _t1 = func(_u, i):
		return [floor((cx + (((i + 0.5) * cw) / float(n))) + 0.5), 471.0]
	var cook = G.merged([{"kind": "cook"}, s.get("cook"), {"x": cx, "y": 382.0, "w": cw, "h": 152.0, "slots": G.gen(n, _t1)}])
	var D = DRINKS_STATION
	var dx = (L.get("drinks") - D.get("x"))
	var _t5 = func(a = null):
		var _t4 = func(_t2, _p3):
			var x = G.at(_t2, 0)
			var y = G.at(_t2, 1)
			var f = G.at(_t2, 2)
			return [(x + dx), y, f]
		return G.map(a, _t4)
	var shift = _t5
	var fl = flavorList()
	var _t7 = func(_t6, i_2):
		var x_2 = G.at(_t6, 0)
		var y_2 = G.at(_t6, 1)
		var f_2 = G.at(_t6, 2)
		return [x_2, y_2, (G.i(fl, i_2) if G.t(G.i(fl, i_2)) else f_2)]
	var taps = (D.get("hardSlots") if (G.n(fl) == 3.0) else G.map(D.get("slots"), _t7))
	var drinks = G.merged([D, {"x": L.get("drinks"), "slots": shift.call(taps)}])
	var list = [cook, drinks, G.merged([TRASH_STATION, {"x": L.get("trash")}])]
	if G.t(withBar):
		G.splice(list, 1.0, 0.0, G.merged([{"id": "bar", "kind": "source"}, s.get("bar"), {"x": (488.0 if G.t(L.get("cookLeft")) else 10.0), "y": 382.0, "w": 462.0, "h": 152.0}]))
	return list

static func useShop(id = null):
	var s = (G.i(SHOPS, id) if G.t(G.i(SHOPS, id)) else SHOPS.get("beach"))
	FOODS = {G.s(s.get("main")): s.get("food"), "soda": {"name": "Neon soda", "value": 4.0}}
	TOPPINGS = (G.slice(s.get("toppings"), 0.0, diff().get("toppings")) if G.t(customOrders()) else s.get("toppings"))
	STATIONS = buildStations(s, customOrders())
	RACKS = {"soda": G.merged([SODA_RACK, {"x": s.get("layout").get("rack")}])}
	PLATE_X = s.get("layout").get("plates")
	THEME = s.get("layout").get("theme")
	MENU = [s.get("main"), "soda"]

static func reheatWord():
	return (G.i({"icecream": "CHILL", "sushi": "FRESHEN"}, Save.data.get("shop")) if G.t(G.i({"icecream": "CHILL", "sushi": "FRESHEN"}, Save.data.get("shop"))) else "REHEAT")

static func coldBox():
	return (G.i({"icecream": "FREEZER", "sushi": "FRIDGE"}, Save.data.get("shop")) if G.t(G.i({"icecream": "FREEZER", "sushi": "FRIDGE"}, Save.data.get("shop"))) else "")

static func keeper():
	return (coldBox() if G.t(coldBox()) else "WARMER")

static func ruinKind():
	return ("melt" if (Save.data.get("shop") == "icecream") else ("soggy" if G.includes(["ramen", "sushi", "pho", "dumpling"], Save.data.get("shop")) else "burn"))

static func ruin():
	return G.i(RUIN, ruinKind())

static func shopOrder(id = null):
	return G.indexOf(G.o_keys(SHOPS), id)

static func servedCold():
	return G.includes(["icecream", "sushi"], Save.data.get("shop"))

static func shopUpgrades():
	var su = (G.i(SHOP_UPGRADES, Save.data.get("shop")) if G.t(G.i(SHOP_UPGRADES, Save.data.get("shop"))) else SHOP_UPGRADES.get("beach"))
	var _t1 = (G.i(WARMER_UPGRADES, Save.data.get("shop")) if G.t(G.i(WARMER_UPGRADES, Save.data.get("shop"))) else WARMER_UPGRADES.get("beach"))
	var keep_2 = G.at(_t1, 0)
	var bin = G.at(_t1, 1)
	var names = G.merged([su.get("names"), {"keepwarm": [keep_2, ((G.s(("Freezer" if (coldBox() == "FREEZER") else "Fridge")) + " food stays fresh longer") if G.t(coldBox()) else UPGRADES.get("keepwarm").get("desc"))], "autobin": [bin, UPGRADES.get("autobin").get("desc")], "server": [(G.i(SERVER_UPGRADES, Save.data.get("shop")) if G.t(G.i(SERVER_UPGRADES, Save.data.get("shop"))) else UPGRADES.get("server").get("name")), UPGRADES.get("server").get("desc")], "chef": [(G.i(CHEF_UPGRADES, Save.data.get("shop")) if G.t(G.i(CHEF_UPGRADES, Save.data.get("shop"))) else UPGRADES.get("chef").get("name")), UPGRADES.get("chef").get("desc")], "pay": [(G.i(PAY_UPGRADES, Save.data.get("shop")) if G.t(G.i(PAY_UPGRADES, Save.data.get("shop"))) else UPGRADES.get("pay").get("name")), UPGRADES.get("pay").get("desc")]}])
	var _t6 = func(_t2, _p3):
		var k = G.at(_t2, 0)
		var u = G.at(_t2, 1)
		var _t5 = func(c, _p4):
			return (floor(((c * su.get("costMult")) / 5.0) + 0.5) * 5.0)
		return [k, G.merged([u, {"name": G.i(G.i(names, k), 0.0), "desc": G.i(G.i(names, k), 1.0), "costs": G.map(u.get("costs"), _t5)}])]
	var all = G.map(G.o_entries(UPGRADES), _t6)
	var _t9 = func(_t7, _p8):
		var u_2 = G.at(_t7, 1)
		return (not G.t(u_2.get("not")))
	var _t12 = func(_t10, _p11):
		var u_3 = G.at(_t10, 1)
		return u_3.get("not")
	return G.concat(G.concat(G.filter(all, _t9), [[su.get("special").get("key"), su.get("special")]]), G.filter(all, _t12))

static func barred(key = null):
	return (not (not ((G.t(G.i(UPGRADES, key)) and G.t(G.i(UPGRADES, key).get("not"))) and (Save.upg(G.i(UPGRADES, key).get("not")) > 0.0))))

