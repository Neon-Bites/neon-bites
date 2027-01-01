// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Regulars {
    lateinit var LIST: Arr
    lateinit var TEAMS: Arr
    lateinit var SHOPS: Arr
    lateinit var STEPS: Arr
    lateinit var GIFTS: Arr
    lateinit var queue: Arr
    lateinit var recent: Arr
    var at2: String? = null

    fun setup() {
        LIST = arr(obj("name" to "Rosie", "quirk" to "Big tipper: leaves double tips", "tip" to 2.0, "story" to arr("I moved here last week and I know nobody yet. But your food already feels like home.", "Good news! I got a job at the flower stall. Walter is teaching me the name of every plant.", "I am opening my own flower shop! The first bouquet is for you. Thanks for the warm welcome.")), obj("name" to "Marcus", "quirk" to "Super chilled: waits a lot longer", "patience" to 1.35, "story" to arr("I am the lifeguard here. Nine years, and I still get sand in my sandwich.", "Finn asked me for swimming lessons. A surfer who can't swim! Please don't tell anyone.", "Finn swam to the buoy and back today. I cried a bit. You did not see that, okay?")), obj("name" to "Luna", "quirk" to "On holiday: never in a hurry", "patience" to 1.25, "story" to arr("I came for a week of holiday. That was a month ago. The sunsets keep changing my mind.", "I paint every sunset from that bench. Coco says I should show them to people. Me? No way!", "My first exhibition is tonight, and the biggest painting is of your restaurant!")), obj("name" to "Finn", "quirk" to "Surfer: hates waiting, pays extra", "patience" to 0.85, "pay" to 1.3, "story" to arr("Can't stay, dude, the waves are calling! Okay, maybe one more bite.", "Between us: I am taking swimming lessons. Every surfer has to start somewhere, right?", "I am in the big surf contest! I put your logo on my board. It is my lucky charm.")), obj("name" to "Zoe", "quirk" to "Speed fan: triple tip if you are fast", "fast" to 3.0, "story" to arr("I time everything. Your record is good. Can you beat it tomorrow?", "I am training for the beach race. Jess trains too, but she always turns up late.", "I won the race! Then I ate three meals to celebrate. That was a record as well.")), obj("name" to "Walter", "quirk" to "Storyteller: happy to wait for ages", "patience" to 1.4, "story" to arr("When I was young there was only one food stall on this beach. It was mine.", "My stall had a neon sign, you know. It lit up the whole beach. I still have it somewhere.", "I want you to have my old neon sign. This beach should glow again, and you made it happen.")), obj("name" to "Penny", "quirk" to "Food blogger: the review counts twice", "review" to 2.0, "story" to arr("Hello! I am just a normal customer. Please ignore the camera. And the notebook.", "My post about you got a thousand likes! My mum only clicked on half of them.", "I turned down a job in the big city. All the best food is right here, so I am staying.")), obj("name" to "Ruby", "quirk" to "Night owl: pays double in Neon Rush", "night" to 2.0, "story" to arr("I only wake up when the sun goes down. The neon lights are my morning coffee.", "I study the stars. From this beach you can see Saturn, right above your roof.", "I found a new little star! They let me choose the name. I called it Neon Bite.")), obj("name" to "Dex", "quirk" to "DJ: fills the HEAT bar twice as fast", "heat" to 2.0, "story" to arr("I listen to everything. Your kitchen has a really good beat, did you know that?", "I recorded your sizzle and your bell. With some bass under it, it is a hit!", "My song is on the radio! It is called Order Up. You are the drummer, in a way.")), obj("name" to "Jess", "quirk" to "Always late: waits less, double tips", "patience" to 0.8, "tip" to 2.0, "story" to arr("Sorry I'm late! Am I late? What day is it?", "Zoe gave me a watch. It is very pretty. I never look at it.", "I was on time today! For the first time ever! And then your door was still closed.")), obj("name" to "Coco", "quirk" to "Party starter: adds 2 to your combo", "combo" to 2.0, "story" to arr("Every day is a party if you bring enough balloons. I always bring enough balloons.", "I am planning a secret party for someone. No, I can't tell you who. It starts with a W.", "Walter danced all night at his birthday party! He said your food was the best present.")), obj("name" to "Captain Theo", "quirk" to "Sailor: scares the seagull away", "gull" to true, "story" to arr("Arr! The seagulls fear me. It is the hat. Or perhaps the smell of my boots.", "I sailed around the world twice. Still, I always dreamed of a quiet place with good food.", "I dropped my anchor for good. This is my harbour now, and you are the crew.")), obj("name" to "Benny", "quirk" to "Pocket money: pays a bit less, adds to your combo", "pay" to 0.85, "combo" to 1.0, "story" to arr("I saved my pocket money all week for this. All of it. Even the sticky coin.", "I am building a raft. Otto lends me the wood. Nana Bea says I must wear a helmet.", "The raft floats! We sailed around the pier. I named it after you.")), obj("name" to "Nana Bea", "quirk" to "Sweet grandma: waits for ages and tips well", "patience" to 1.35, "tip" to 1.5, "story" to arr("You remind me of my grandson. He never calls either. Eat something, dear!", "I knit a scarf for Benny. On a beach. In summer. He wears it anyway, bless him.", "I made you an oven glove, dear. There is a little heart on it. That is for you.")), obj("name" to "Priya", "quirk" to "Dancer: fills the HEAT bar faster", "heat" to 1.6, "story" to arr("I teach dancing on the sand. The hard part is the sand in everyone's shoes.", "Otto joined my class! He is very strong and has no rhythm at all. We love him.", "Our show was sold out! At the end the whole beach danced. Even the seagulls.")), obj("name" to "Otto", "quirk" to "Strongman: pays extra, never in a hurry", "pay" to 1.15, "patience" to 1.15, "story" to arr("I can lift a boat. Opening a jar of pickles? That I cannot do.", "Priya says I dance like a fridge. A happy fridge! I practise every night.", "I danced on stage and nobody laughed! Well, one person. It was me. From joy.")), obj("name" to "Amina", "quirk" to "Star student: triple tip if you are fast", "fast" to 3.0, "story" to arr("I study to become a doctor. This is my only break, so please be quick!", "Officer Hale tests me with flash cards. He now knows every bone in the foot.", "I passed! You may call me Doctor Amina. My first advice: more breaks here!")), obj("name" to "Spike", "quirk" to "Punk rocker: impatient, but tips double", "patience" to 0.85, "tip" to 2.0, "story" to arr("Everybody thinks I am scary. I have a rabbit. His name is Buttons.", "My band needs a singer. Lily tried. She is seven and louder than all of us.", "We played our first concert! Buttons sat in the front row with tiny earmuffs.")), obj("name" to "Lily", "quirk" to "Cheerful kid: adds 2 to your combo", "combo" to 2.0, "story" to arr("My tooth fell out right here! The tooth fairy found me even on the beach.", "I am the singer of Spike's band now. I only know one song. It is very long.", "Everyone sang my song! Mum says I may stay up late. This is the best day.")), obj("name" to "Officer Hale", "quirk" to "Beach patrol: scares the seagull away", "gull" to true, "story" to arr("I guard this beach. Most crimes here are done by seagulls.", "I nearly caught the leader. A big one. He looked me in the eye and laughed.", "We made peace, the seagull and I. He salutes me now. I think it is a salute.")), obj("name" to "Kenji", "quirk" to "Marathon runner: triple tip if you are fast", "fast" to 3.0, "story" to arr("I run every morning before the sun wakes up. Then I need a very long sit.", "Duke raced me on his horse. The horse stopped here for a snack. I won!", "I finished the big marathon! The last kilometre I only thought about this place.")), obj("name" to "Valentina", "quirk" to "Opera star: leaves double tips", "tip" to 2.0, "story" to arr("I sing in the shower, in the car and in the lift. People have started taking the stairs.", "Harpreet drove me to the opera. We sang the whole way. He is a wonderful tenor!", "Tonight I sing at the grand opera. Harpreet sings with me. Come, front row!")), obj("name" to "Harpreet", "quirk" to "Taxi driver: hates waiting, pays extra", "patience" to 0.85, "pay" to 1.25, "story" to arr("Twenty years of driving and I know every shortcut. Except the one to the bank.", "Valentina says I have a golden voice. My passengers used to say: please, the radio.", "I sang on a real stage! I still drive my taxi. Now people ask me to sing.")), obj("name" to "Skye", "quirk" to "Streamer: the review counts twice", "review" to 2.0, "story" to arr("I play games and people watch. My gran calls it a very strange job.", "Kofi made the music for my channel. My viewers like it more than me.", "One million followers! I showed them your kitchen. They all said: wow.")), obj("name" to "Duke", "quirk" to "Cowboy: relaxed and pays a bit extra", "patience" to 1.2, "pay" to 1.1, "story" to arr("I rode here from very far away. My horse chose the way. She likes the sea.", "My horse only has eyes for Ingrid's snow sculptures. Now she wants a carrot nose.", "I bought a little ranch behind the dunes. My horse picked it. It has a sea view.")), obj("name" to "Ingrid", "quirk" to "From the snowy north: waits a lot longer", "patience" to 1.35, "story" to arr("At home it is dark until noon. Here the sun even shines on my toes!", "I build snowmen out of sand now. Kofi put his sunglasses on one. Very cool.", "I sent my family a photo of the beach. They all arrive on Friday. All forty.")), obj("name" to "Kofi", "quirk" to "Drummer: fills the HEAT bar twice as fast", "heat" to 2.0, "story" to arr("I drum on everything. Tables, buckets, my own knees. Sorry about your counter.", "Skye asked me for a song. I used the sound of the waves. And one angry crab.", "People hum my song on the beach! The crab gets half of the fame.")), obj("name" to "Professor Quill", "quirk" to "Deep in thought: happy to wait for ages", "patience" to 1.45, "story" to arr("I am writing a book about happiness. Page one took me nine years.", "Ingrid asked how it ends. I had never thought about that. So I came here to think.", "The book is done! The last line is: go where they know your name. That is here.")), obj("name" to "Mei", "quirk" to "Painter: leaves double tips", "tip" to 2.0, "story" to arr("I paint people when they do not notice. You frown when you work. It is charming.", "Hugo and I had a painting contest. We both painted your restaurant!", "Our pictures hang in a museum! Side by side. Yours is the one with the crowd.")), obj("name" to "Rocky", "quirk" to "Boxer: pays extra, fills the HEAT bar", "pay" to 1.15, "heat" to 1.4, "story" to arr("I have won thirty fights. I am still afraid of the dentist. Tell nobody.", "Tilly came to my training. She told me to smile more. My punches got better!", "I am the world champion! I thanked Tilly, my mum and this restaurant.")), obj("name" to "Tilly", "quirk" to "Birthday girl: adds 2 to your combo", "combo" to 2.0, "story" to arr("Today is my birthday. Yesterday too. I think tomorrow looks good as well.", "Rocky gave me a pair of boxing gloves. They are bigger than my head!", "My real birthday came and everybody was there. I blew out all the candles!")), obj("name" to "Salma", "quirk" to "Writer: the review counts twice", "review" to 2.0, "story" to arr("I am writing a detective story. The clue is always hidden in a restaurant.", "Mei drew the cover for my book. The thief looks a little like a seagull.", "My book is in every shop window! Page one: it all began at this counter.")), obj("name" to "Pirate Pete", "quirk" to "Pirate: scares the seagull away", "gull" to true, "story" to arr("I have a treasure map. I spilled something on it. Now the X is a big brown blob.", "Nina showed me how to walk on my toes. Very useful for a pirate! Nobody hears me.", "I found the treasure! A box full of old photos of this beach. Best gold there is.")), obj("name" to "Nina", "quirk" to "Ballerina: triple tip if you are fast", "fast" to 3.0, "story" to arr("I dance eight hours a day. My feet have asked for a holiday.", "Pirate Pete came to my show and cried. Then he said it was the wind. Indoors.", "I got the main part! Swan number one. I will wave at you from the stage.")), obj("name" to "Hugo", "quirk" to "Artist: never in a hurry, tips well", "patience" to 1.25, "tip" to 1.4, "story" to arr("I have painted the same boat for six months. Last week it sailed away.", "Zara asked for a portrait. She wants a bigger crown on it. Much bigger.", "I sold the portrait! No, wait. I gave it to Zara. Her smile was worth more.")), obj("name" to "Zara", "quirk" to "Queen for a day: pays extra", "pay" to 1.25, "story" to arr("I won this crown at the fair. I have not taken it off for three weeks.", "Being a queen is hard work. Everyone waves. My arm hurts. Please keep waving.", "I opened a library for the kids of the beach. That is what queens are for.")), obj("name" to "Grandpa Joe", "quirk" to "Fisherman: happy to wait for ages", "patience" to 1.45, "story" to arr("I have fished here for fifty years. The fish know me. They wave.", "Leo asked me where the sea ends. We are going to find out on Sunday. By boat.", "We did not find the end. We found a whale! Leo says that is much better.")), obj("name" to "Stella", "quirk" to "Astronaut: pays double in Neon Rush", "night" to 2.0, "story" to arr("From space this beach is one tiny light. I always look for it.", "I grow a tomato plant for the space station. Leo writes down every leaf.", "I go to the moon in May! There is a photo of this place in my helmet.")), obj("name" to "Leo", "quirk" to "Bookworm: waits a lot longer", "patience" to 1.35, "story" to arr("I have read every book in school. Now I read the menus. Yours is a good one.", "Grandpa Joe tells stories that are in no book. So I am writing them down.", "Our book is finished! Grandpa Joe drew the whale. It looks like a potato.")), obj("name" to "Bianca", "quirk" to "Tennis ace: triple tip if you are fast", "fast" to 3.0, "story" to arr("My serve is the fastest on the beach. Yours is not bad either!", "I lost a match to Stella. She said gravity is easy after space. No fair!", "I won the golden cup! It is on my shelf, next to your napkin.")), obj("name" to "Hiro", "quirk" to "Gamer: adds 2 to your combo", "combo" to 2.0, "story" to arr("I once played for a whole day. When I came out, it was a different day.", "Olga says fresh air has great graphics. I must admit: she is right.", "I made my own game! It is about a busy chef on a beach. Guess who.")), obj("name" to "Olga", "quirk" to "Gardener: tips well and likes to wait", "patience" to 1.2, "tip" to 1.5, "story" to arr("I talk to my flowers. The sunflower is a terrible gossip.", "Hiro planted a cactus and named it Player One. He waters it with a tiny spoon.", "My garden won first prize! I planted a row just for you, next to the gate.")), obj("name" to "Magnus", "quirk" to "Viking: scares the seagull away", "gull" to true, "story" to arr("My beard has its own comb. And its own birthday. It is older than my car.", "Fatou wants to braid my beard for the parade. I said no. Then I said maybe.", "My beard won the parade! Fatou put flowers in it. The bees are very happy.")), obj("name" to "Fatou", "quirk" to "Fashion star: leaves double tips", "tip" to 2.0, "story" to arr("I sew all my clothes myself. This scarf used to be a curtain. Shh!", "I made a cape for Magnus. He runs along the beach in it. He is so happy.", "My fashion show is tonight! Everybody walks: Magnus, Wanda, even the crab.")), obj("name" to "Rio", "quirk" to "Football fan: fills the HEAT bar twice as fast", "heat" to 2.0, "story" to arr("My team has not won since I was born. I am sure it is not my fault.", "Milo is our new keeper. He is small, but the ball is afraid of him.", "We won the cup! I lost my voice. I am whispering this to you. Goal!")), obj("name" to "Wanda", "quirk" to "Witch: pays double in Neon Rush", "night" to 2.0, "story" to arr("I am a real witch. My broom is being repaired. That is why I took the bus.", "I read Santiago's future in a cup. It said: more music. So he bought a guitar.", "My best spell? I wished for a place with good friends. And look around you!")), obj("name" to "Milo", "quirk" to "King of the sandcastle: adds to your combo", "combo" to 1.0, "pay" to 1.05, "story" to arr("I am the king of the sandcastle. The sea attacks every evening at six.", "Rio taught me to dive for the ball. Now I dive for everything. Even crumbs.", "My castle survived the night! We built a wall together. All of us did.")), obj("name" to "Santiago", "quirk" to "Musician: fills the HEAT bar, tips well", "heat" to 1.5, "tip" to 1.4, "story" to arr("I play the trumpet. My neighbours gave me a gift: a house far away.", "Wanda told me to buy a guitar. The neighbours sent her flowers.", "I wrote a song about this beach. The chorus is just your name. Very catchy.")))
        TEAMS = arr(arr(0.0, 5.0, 2.0, 10.0), arr(1.0, 3.0, 4.0, 9.0), arr(6.0, 7.0, 8.0, 11.0), arr(12.0, 13.0, 14.0, 15.0), arr(16.0, 17.0, 18.0, 19.0), arr(20.0, 21.0, 22.0, 23.0), arr(24.0, 25.0, 26.0, 27.0), arr(28.0, 29.0, 30.0, 31.0), arr(32.0, 33.0, 34.0, 35.0), arr(36.0, 37.0, 38.0, 39.0), arr(40.0, 41.0, 42.0, 43.0), arr(44.0, 45.0, 46.0, 47.0))
        SHOPS = arr("hotdog", "donut", "pizza", "beach", "taco", "ramen", "sushi", "crepe", "waffle", "kebab", "dumpling", "pho", "curry", "fishchips", "bbq", "paella", "icecream")
        STEPS = arr(3.0, 8.0, 15.0)
        GIFTS = arr(10.0, 30.0, 80.0)
        queue = arr()
        recent = arr()
        at2 = ""
    }

    fun here(shop_: String? = null): Arr {
        val shop: String? = shop_ ?: (Save.data["shop"] as String?)
        val n: Double = maxOf(0.0, Regulars.SHOPS.indexOf(shop))
        val k: Double = (n % 6.0)
        val lap: Double = floor((n / 6.0))
        val one: Arr? = (Regulars.TEAMS[(2.0 * k)] as Arr?)
        val two: Arr? = (Regulars.TEAMS[((((2.0 * k) + 1.0) + (2.0 * lap)) % 12.0)] as Arr?)
        return one!!.concat(two!!)
    }

    fun book(shop: String? = (Save.data["shop"] as String?)): Obj? {
        val d: Obj = Save.data
        if (!((d["pals"] as Obj?) != null)) {
            d["pals"] = obj()
            val old: Obj = d["friends"].let { _t203 -> if (truthy(_t203)) (_t203 as Obj) else obj() }
            val told: Obj = ((d["heard"] as Obj?) ?: obj())
            val heard: Obj = obj()
            for (_s in d.a("owned")) {
                val s = (_s as String?)
                val b: Obj? = run { (d["pals"] as Obj?)!![str(s)] = obj(); ((d["pals"] as Obj?)!![str(s)] as Obj?) }
                for (_i in Regulars.here(s)) {
                    val i = num(_i)
                    if (truthy(old[str(i)])) {
                        b!![str(i)] = (old[str(i)] as Double?)
                        if (truthy((told[("p" + str(i))] as Double?))) {
                            heard["${str(s)}_${str(i)}"] = (told[("p" + str(i))] as Double?)
                        }
                    }
                }
            }
            d["heard"] = heard
        }
        val all: Obj? = (d["pals"] as Obj?)
        return run { all!![str(shop)] = ((all!![str(shop)] as Obj?) ?: obj()); (all!![str(shop)] as Obj?) }
    }

    fun fresh(who: Double): Boolean {
        Regulars.book()
        return (Regulars.hearts(who) > (((Save.data["heard"] as Obj?) ?: obj())["${str((Save.data["shop"] as String?))}_${str(who)}"] as Double?).let { _t204 -> if (truthy(_t204)) num(_t204) else 0.0 })
    }

    fun news(): Boolean {
        return Regulars.here().some { _i, _ ->
            val i = num(_i)
            Regulars.fresh(i)
        }
    }

    fun read(who: Double) {
        if (!Regulars.fresh(who)) {
            return
        }
        val h: Obj? = run { Save.data["heard"] = ((Save.data["heard"] as Obj?) ?: obj()); (Save.data["heard"] as Obj?) }
        h!!["${str((Save.data["shop"] as String?))}_${str(who)}"] = Regulars.hearts(who)
        Save.write()
    }

    fun visits(who: Double?): Double {
        return (Regulars.book()!![str(who)] as Double?).let { _t205 -> if (truthy(_t205)) num(_t205) else 0.0 }
    }

    fun hearts(who: Double?): Double {
        return Regulars.STEPS.filter { _n, _ ->
            val n = num(_n)
            (Regulars.visits(who) >= n)
        }.len
    }

    fun best(): Double {
        Regulars.book()
        var n: Double = 0.0
        for (_b in (Save.data["pals"] as Obj?)!!.values()) {
            val b = (_b as Obj)
            n += b.values().filter { _v, _ ->
                val v = (_v as Double?)
                (num(v) >= Regulars.STEPS.d(2))
            }.len
        }
        return n
    }

    fun visit(who: Double?): Double? {
        val f: Obj? = Regulars.book()
        val was: Double = Regulars.hearts(who)
        f!![str(who)] = ((f!![str(who)] as Double?).let { _t207 -> if (truthy(_t207)) num(_t207) else 0.0 } + 1.0)
        return (if ((Regulars.hearts(who) > was)) (Regulars.GIFTS[was] as Double?) else 0.0)
    }

    fun deal(): Double? {
        if ((Regulars.at2 != (Save.data["shop"] as String?))) {
            Regulars.at2 = (Save.data["shop"] as String?)
            Regulars.queue = arr()
            Regulars.recent = arr()
        }
        if (!truthy(Regulars.queue.len)) {
            Regulars.queue = Regulars.recent.concat(Regulars.here().filter { _i, _ ->
                val i = num(_i)
                !Regulars.recent.has(i)
            }.sort { _, _ -> (random() - 0.5) })
        }
        val who: Double? = (Regulars.queue.pop() as Double?)
        Regulars.recent = arr(who).concat(Regulars.recent).slice(0.0, 5.0)
        return who
    }
}
