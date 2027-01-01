# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Regulars
extends RefCounted

static var LIST
static var TEAMS
static var SHOPS
static var STEPS
static var GIFTS
static var queue
static var recent
static var at

static func setup():
	pass
	LIST = [{"name": "Rosie", "quirk": "Big tipper: leaves double tips", "tip": 2.0, "story": ["I moved here last week and I know nobody yet. But your food already feels like home.", "Good news! I got a job at the flower stall. Walter is teaching me the name of every plant.", "I am opening my own flower shop! The first bouquet is for you. Thanks for the warm welcome."]}, {"name": "Marcus", "quirk": "Super chilled: waits a lot longer", "patience": 1.35, "story": ["I am the lifeguard here. Nine years, and I still get sand in my sandwich.", "Finn asked me for swimming lessons. A surfer who can't swim! Please don't tell anyone.", "Finn swam to the buoy and back today. I cried a bit. You did not see that, okay?"]}, {"name": "Luna", "quirk": "On holiday: never in a hurry", "patience": 1.25, "story": ["I came for a week of holiday. That was a month ago. The sunsets keep changing my mind.", "I paint every sunset from that bench. Coco says I should show them to people. Me? No way!", "My first exhibition is tonight, and the biggest painting is of your restaurant!"]}, {"name": "Finn", "quirk": "Surfer: hates waiting, pays extra", "patience": 0.85, "pay": 1.3, "story": ["Can't stay, dude, the waves are calling! Okay, maybe one more bite.", "Between us: I am taking swimming lessons. Every surfer has to start somewhere, right?", "I am in the big surf contest! I put your logo on my board. It is my lucky charm."]}, {"name": "Zoe", "quirk": "Speed fan: triple tip if you are fast", "fast": 3.0, "story": ["I time everything. Your record is good. Can you beat it tomorrow?", "I am training for the beach race. Jess trains too, but she always turns up late.", "I won the race! Then I ate three meals to celebrate. That was a record as well."]}, {"name": "Walter", "quirk": "Storyteller: happy to wait for ages", "patience": 1.4, "story": ["When I was young there was only one food stall on this beach. It was mine.", "My stall had a neon sign, you know. It lit up the whole beach. I still have it somewhere.", "I want you to have my old neon sign. This beach should glow again, and you made it happen."]}, {"name": "Penny", "quirk": "Food blogger: the review counts twice", "review": 2.0, "story": ["Hello! I am just a normal customer. Please ignore the camera. And the notebook.", "My post about you got a thousand likes! My mum only clicked on half of them.", "I turned down a job in the big city. All the best food is right here, so I am staying."]}, {"name": "Ruby", "quirk": "Night owl: pays double in Neon Rush", "night": 2.0, "story": ["I only wake up when the sun goes down. The neon lights are my morning coffee.", "I study the stars. From this beach you can see Saturn, right above your roof.", "I found a new little star! They let me choose the name. I called it Neon Bite."]}, {"name": "Dex", "quirk": "DJ: fills the HEAT bar twice as fast", "heat": 2.0, "story": ["I listen to everything. Your kitchen has a really good beat, did you know that?", "I recorded your sizzle and your bell. With some bass under it, it is a hit!", "My song is on the radio! It is called Order Up. You are the drummer, in a way."]}, {"name": "Jess", "quirk": "Always late: waits less, double tips", "patience": 0.8, "tip": 2.0, "story": ["Sorry I'm late! Am I late? What day is it?", "Zoe gave me a watch. It is very pretty. I never look at it.", "I was on time today! For the first time ever! And then your door was still closed."]}, {"name": "Coco", "quirk": "Party starter: adds 2 to your combo", "combo": 2.0, "story": ["Every day is a party if you bring enough balloons. I always bring enough balloons.", "I am planning a secret party for someone. No, I can't tell you who. It starts with a W.", "Walter danced all night at his birthday party! He said your food was the best present."]}, {"name": "Captain Theo", "quirk": "Sailor: scares the seagull away", "gull": true, "story": ["Arr! The seagulls fear me. It is the hat. Or perhaps the smell of my boots.", "I sailed around the world twice. Still, I always dreamed of a quiet place with good food.", "I dropped my anchor for good. This is my harbour now, and you are the crew."]}, {"name": "Benny", "quirk": "Pocket money: pays a bit less, adds to your combo", "pay": 0.85, "combo": 1.0, "story": ["I saved my pocket money all week for this. All of it. Even the sticky coin.", "I am building a raft. Otto lends me the wood. Nana Bea says I must wear a helmet.", "The raft floats! We sailed around the pier. I named it after you."]}, {"name": "Nana Bea", "quirk": "Sweet grandma: waits for ages and tips well", "patience": 1.35, "tip": 1.5, "story": ["You remind me of my grandson. He never calls either. Eat something, dear!", "I knit a scarf for Benny. On a beach. In summer. He wears it anyway, bless him.", "I made you an oven glove, dear. There is a little heart on it. That is for you."]}, {"name": "Priya", "quirk": "Dancer: fills the HEAT bar faster", "heat": 1.6, "story": ["I teach dancing on the sand. The hard part is the sand in everyone's shoes.", "Otto joined my class! He is very strong and has no rhythm at all. We love him.", "Our show was sold out! At the end the whole beach danced. Even the seagulls."]}, {"name": "Otto", "quirk": "Strongman: pays extra, never in a hurry", "pay": 1.15, "patience": 1.15, "story": ["I can lift a boat. Opening a jar of pickles? That I cannot do.", "Priya says I dance like a fridge. A happy fridge! I practise every night.", "I danced on stage and nobody laughed! Well, one person. It was me. From joy."]}, {"name": "Amina", "quirk": "Star student: triple tip if you are fast", "fast": 3.0, "story": ["I study to become a doctor. This is my only break, so please be quick!", "Officer Hale tests me with flash cards. He now knows every bone in the foot.", "I passed! You may call me Doctor Amina. My first advice: more breaks here!"]}, {"name": "Spike", "quirk": "Punk rocker: impatient, but tips double", "patience": 0.85, "tip": 2.0, "story": ["Everybody thinks I am scary. I have a rabbit. His name is Buttons.", "My band needs a singer. Lily tried. She is seven and louder than all of us.", "We played our first concert! Buttons sat in the front row with tiny earmuffs."]}, {"name": "Lily", "quirk": "Cheerful kid: adds 2 to your combo", "combo": 2.0, "story": ["My tooth fell out right here! The tooth fairy found me even on the beach.", "I am the singer of Spike's band now. I only know one song. It is very long.", "Everyone sang my song! Mum says I may stay up late. This is the best day."]}, {"name": "Officer Hale", "quirk": "Beach patrol: scares the seagull away", "gull": true, "story": ["I guard this beach. Most crimes here are done by seagulls.", "I nearly caught the leader. A big one. He looked me in the eye and laughed.", "We made peace, the seagull and I. He salutes me now. I think it is a salute."]}, {"name": "Kenji", "quirk": "Marathon runner: triple tip if you are fast", "fast": 3.0, "story": ["I run every morning before the sun wakes up. Then I need a very long sit.", "Duke raced me on his horse. The horse stopped here for a snack. I won!", "I finished the big marathon! The last kilometre I only thought about this place."]}, {"name": "Valentina", "quirk": "Opera star: leaves double tips", "tip": 2.0, "story": ["I sing in the shower, in the car and in the lift. People have started taking the stairs.", "Harpreet drove me to the opera. We sang the whole way. He is a wonderful tenor!", "Tonight I sing at the grand opera. Harpreet sings with me. Come, front row!"]}, {"name": "Harpreet", "quirk": "Taxi driver: hates waiting, pays extra", "patience": 0.85, "pay": 1.25, "story": ["Twenty years of driving and I know every shortcut. Except the one to the bank.", "Valentina says I have a golden voice. My passengers used to say: please, the radio.", "I sang on a real stage! I still drive my taxi. Now people ask me to sing."]}, {"name": "Skye", "quirk": "Streamer: the review counts twice", "review": 2.0, "story": ["I play games and people watch. My gran calls it a very strange job.", "Kofi made the music for my channel. My viewers like it more than me.", "One million followers! I showed them your kitchen. They all said: wow."]}, {"name": "Duke", "quirk": "Cowboy: relaxed and pays a bit extra", "patience": 1.2, "pay": 1.1, "story": ["I rode here from very far away. My horse chose the way. She likes the sea.", "My horse only has eyes for Ingrid's snow sculptures. Now she wants a carrot nose.", "I bought a little ranch behind the dunes. My horse picked it. It has a sea view."]}, {"name": "Ingrid", "quirk": "From the snowy north: waits a lot longer", "patience": 1.35, "story": ["At home it is dark until noon. Here the sun even shines on my toes!", "I build snowmen out of sand now. Kofi put his sunglasses on one. Very cool.", "I sent my family a photo of the beach. They all arrive on Friday. All forty."]}, {"name": "Kofi", "quirk": "Drummer: fills the HEAT bar twice as fast", "heat": 2.0, "story": ["I drum on everything. Tables, buckets, my own knees. Sorry about your counter.", "Skye asked me for a song. I used the sound of the waves. And one angry crab.", "People hum my song on the beach! The crab gets half of the fame."]}, {"name": "Professor Quill", "quirk": "Deep in thought: happy to wait for ages", "patience": 1.45, "story": ["I am writing a book about happiness. Page one took me nine years.", "Ingrid asked how it ends. I had never thought about that. So I came here to think.", "The book is done! The last line is: go where they know your name. That is here."]}, {"name": "Mei", "quirk": "Painter: leaves double tips", "tip": 2.0, "story": ["I paint people when they do not notice. You frown when you work. It is charming.", "Hugo and I had a painting contest. We both painted your restaurant!", "Our pictures hang in a museum! Side by side. Yours is the one with the crowd."]}, {"name": "Rocky", "quirk": "Boxer: pays extra, fills the HEAT bar", "pay": 1.15, "heat": 1.4, "story": ["I have won thirty fights. I am still afraid of the dentist. Tell nobody.", "Tilly came to my training. She told me to smile more. My punches got better!", "I am the world champion! I thanked Tilly, my mum and this restaurant."]}, {"name": "Tilly", "quirk": "Birthday girl: adds 2 to your combo", "combo": 2.0, "story": ["Today is my birthday. Yesterday too. I think tomorrow looks good as well.", "Rocky gave me a pair of boxing gloves. They are bigger than my head!", "My real birthday came and everybody was there. I blew out all the candles!"]}, {"name": "Salma", "quirk": "Writer: the review counts twice", "review": 2.0, "story": ["I am writing a detective story. The clue is always hidden in a restaurant.", "Mei drew the cover for my book. The thief looks a little like a seagull.", "My book is in every shop window! Page one: it all began at this counter."]}, {"name": "Pirate Pete", "quirk": "Pirate: scares the seagull away", "gull": true, "story": ["I have a treasure map. I spilled something on it. Now the X is a big brown blob.", "Nina showed me how to walk on my toes. Very useful for a pirate! Nobody hears me.", "I found the treasure! A box full of old photos of this beach. Best gold there is."]}, {"name": "Nina", "quirk": "Ballerina: triple tip if you are fast", "fast": 3.0, "story": ["I dance eight hours a day. My feet have asked for a holiday.", "Pirate Pete came to my show and cried. Then he said it was the wind. Indoors.", "I got the main part! Swan number one. I will wave at you from the stage."]}, {"name": "Hugo", "quirk": "Artist: never in a hurry, tips well", "patience": 1.25, "tip": 1.4, "story": ["I have painted the same boat for six months. Last week it sailed away.", "Zara asked for a portrait. She wants a bigger crown on it. Much bigger.", "I sold the portrait! No, wait. I gave it to Zara. Her smile was worth more."]}, {"name": "Zara", "quirk": "Queen for a day: pays extra", "pay": 1.25, "story": ["I won this crown at the fair. I have not taken it off for three weeks.", "Being a queen is hard work. Everyone waves. My arm hurts. Please keep waving.", "I opened a library for the kids of the beach. That is what queens are for."]}, {"name": "Grandpa Joe", "quirk": "Fisherman: happy to wait for ages", "patience": 1.45, "story": ["I have fished here for fifty years. The fish know me. They wave.", "Leo asked me where the sea ends. We are going to find out on Sunday. By boat.", "We did not find the end. We found a whale! Leo says that is much better."]}, {"name": "Stella", "quirk": "Astronaut: pays double in Neon Rush", "night": 2.0, "story": ["From space this beach is one tiny light. I always look for it.", "I grow a tomato plant for the space station. Leo writes down every leaf.", "I go to the moon in May! There is a photo of this place in my helmet."]}, {"name": "Leo", "quirk": "Bookworm: waits a lot longer", "patience": 1.35, "story": ["I have read every book in school. Now I read the menus. Yours is a good one.", "Grandpa Joe tells stories that are in no book. So I am writing them down.", "Our book is finished! Grandpa Joe drew the whale. It looks like a potato."]}, {"name": "Bianca", "quirk": "Tennis ace: triple tip if you are fast", "fast": 3.0, "story": ["My serve is the fastest on the beach. Yours is not bad either!", "I lost a match to Stella. She said gravity is easy after space. No fair!", "I won the golden cup! It is on my shelf, next to your napkin."]}, {"name": "Hiro", "quirk": "Gamer: adds 2 to your combo", "combo": 2.0, "story": ["I once played for a whole day. When I came out, it was a different day.", "Olga says fresh air has great graphics. I must admit: she is right.", "I made my own game! It is about a busy chef on a beach. Guess who."]}, {"name": "Olga", "quirk": "Gardener: tips well and likes to wait", "patience": 1.2, "tip": 1.5, "story": ["I talk to my flowers. The sunflower is a terrible gossip.", "Hiro planted a cactus and named it Player One. He waters it with a tiny spoon.", "My garden won first prize! I planted a row just for you, next to the gate."]}, {"name": "Magnus", "quirk": "Viking: scares the seagull away", "gull": true, "story": ["My beard has its own comb. And its own birthday. It is older than my car.", "Fatou wants to braid my beard for the parade. I said no. Then I said maybe.", "My beard won the parade! Fatou put flowers in it. The bees are very happy."]}, {"name": "Fatou", "quirk": "Fashion star: leaves double tips", "tip": 2.0, "story": ["I sew all my clothes myself. This scarf used to be a curtain. Shh!", "I made a cape for Magnus. He runs along the beach in it. He is so happy.", "My fashion show is tonight! Everybody walks: Magnus, Wanda, even the crab."]}, {"name": "Rio", "quirk": "Football fan: fills the HEAT bar twice as fast", "heat": 2.0, "story": ["My team has not won since I was born. I am sure it is not my fault.", "Milo is our new keeper. He is small, but the ball is afraid of him.", "We won the cup! I lost my voice. I am whispering this to you. Goal!"]}, {"name": "Wanda", "quirk": "Witch: pays double in Neon Rush", "night": 2.0, "story": ["I am a real witch. My broom is being repaired. That is why I took the bus.", "I read Santiago's future in a cup. It said: more music. So he bought a guitar.", "My best spell? I wished for a place with good friends. And look around you!"]}, {"name": "Milo", "quirk": "King of the sandcastle: adds to your combo", "combo": 1.0, "pay": 1.05, "story": ["I am the king of the sandcastle. The sea attacks every evening at six.", "Rio taught me to dive for the ball. Now I dive for everything. Even crumbs.", "My castle survived the night! We built a wall together. All of us did."]}, {"name": "Santiago", "quirk": "Musician: fills the HEAT bar, tips well", "heat": 1.5, "tip": 1.4, "story": ["I play the trumpet. My neighbours gave me a gift: a house far away.", "Wanda told me to buy a guitar. The neighbours sent her flowers.", "I wrote a song about this beach. The chorus is just your name. Very catchy."]}]
	TEAMS = [[0.0, 5.0, 2.0, 10.0], [1.0, 3.0, 4.0, 9.0], [6.0, 7.0, 8.0, 11.0], [12.0, 13.0, 14.0, 15.0], [16.0, 17.0, 18.0, 19.0], [20.0, 21.0, 22.0, 23.0], [24.0, 25.0, 26.0, 27.0], [28.0, 29.0, 30.0, 31.0], [32.0, 33.0, 34.0, 35.0], [36.0, 37.0, 38.0, 39.0], [40.0, 41.0, 42.0, 43.0], [44.0, 45.0, 46.0, 47.0]]
	SHOPS = ["hotdog", "donut", "pizza", "beach", "taco", "ramen", "sushi", "crepe", "waffle", "kebab", "dumpling", "pho", "curry", "fishchips", "bbq", "paella", "icecream"]
	STEPS = [3.0, 8.0, 15.0]
	GIFTS = [10.0, 30.0, 80.0]
	queue = []
	recent = []
	at = ""

static func here(shop = null):
	if shop == null: shop = Save.data.get("shop")
	var n = max(0.0, G.indexOf(SHOPS, shop))
	var k = fmod(n, 6.0)
	var lap = floor((n / 6.0))
	var one = G.i(TEAMS, (2.0 * k))
	var two = G.i(TEAMS, fmod((((2.0 * k) + 1.0) + (2.0 * lap)), 12.0))
	return G.concat(one, two)

static func book(shop = null):
	if shop == null: shop = Save.data.get("shop")
	var d = Save.data
	if (not G.t(d.get("pals"))):
		d.pals = {}
		var old = (d.get("friends") if G.t(d.get("friends")) else {})
		var told = (d.get("heard") if G.t(d.get("heard")) else {})
		var heard = {}
		for s in d.get("owned"):
			G.si(d.get("pals"), s, {})
			var b = G.i(d.get("pals"), s)
			for i in here(s):
				if G.t(G.i(old, i)):
					G.si(b, i, G.i(old, i))
					if G.t(G.i(told, ("p" + G.s(i)))):
						G.si(heard, (G.s(s) + "_" + G.s(i)), G.i(told, ("p" + G.s(i))))
		d.heard = heard
	var all = d.get("pals")
	G.si(all, shop, (G.i(all, shop) if G.t(G.i(all, shop)) else {}))
	return G.i(all, shop)

static func fresh(who = null, _p1 = null, _p2 = null):
	book()
	return (hearts(who) > (G.i((Save.data.get("heard") if G.t(Save.data.get("heard")) else {}), (G.s(Save.data.get("shop")) + "_" + G.s(who))) if G.t(G.i((Save.data.get("heard") if G.t(Save.data.get("heard")) else {}), (G.s(Save.data.get("shop")) + "_" + G.s(who)))) else 0.0))

static func news():
	var _t2 = func(i, _p1):
		return fresh(i)
	return G.some(here(), _t2)

static func read(who = null):
	if (not G.t(fresh(who))):
		return
	Save.data.heard = (Save.data.get("heard") if G.t(Save.data.get("heard")) else {})
	var h = Save.data.get("heard")
	G.si(h, (G.s(Save.data.get("shop")) + "_" + G.s(who)), hearts(who))
	Save.write()

static func visits(who = null):
	return (G.i(book(), who) if G.t(G.i(book(), who)) else 0.0)

static func hearts(who = null, _p1 = null, _p2 = null):
	var _t4 = func(n, _p3):
		return (visits(who) >= n)
	return G.n(G.filter(STEPS, _t4))

static func best():
	book()
	var n = 0.0
	for b in G.o_values(Save.data.get("pals")):
		var _t2 = func(v, _p1):
			return (v >= G.i(STEPS, 2.0))
		n += G.n(G.filter(G.o_values(b), _t2))
	return n

static func visit(who = null):
	var f = book()
	var was = hearts(who)
	G.si(f, who, ((G.i(f, who) if G.t(G.i(f, who)) else 0.0) + 1.0))
	return (G.i(GIFTS, was) if (hearts(who) > was) else 0.0)

static func deal():
	if (not G.eq(at, Save.data.get("shop"))):
		at = Save.data.get("shop")
		queue = []
		recent = []
	if (not G.t(G.n(queue))):
		var _t2 = func(i, _p1):
			return (not G.includes(recent, i))
		var _t5 = func(_p3, _p4):
			return (randf() - 0.5)
		queue = (recent + G.sort(G.filter(here(), _t2), _t5))
	var who = G.pop(queue)
	recent = G.slice(([who] + recent), 0.0, 5.0)
	return who

