/* =====================================================================
   REGULARS – 64 characters. Each restaurant has 12 of them, so a new
   restaurant means new faces: nobody comes along from the one before.
   Each has a quirk that changes how they behave, and becomes a better
   friend the more often you serve them. Hearts are kept per restaurant.
   patience / tip / pay are multipliers; the other quirks are used in game.js.
   ===================================================================== */
const Regulars = {
  LIST: [
    // same order as img/person0..63
    {
      name: 'Rosie',
      quirk: 'Big tipper: leaves double tips',
      tip: 2,
      story: [
        'I moved here last week and I know nobody yet. But your food already feels like home.',
        'Good news! I got a job at the flower stall. Walter is teaching me the name of every plant.',
        'I am opening my own flower shop! The first bouquet is for you. Thanks for the warm welcome.',
      ],
    },
    {
      name: 'Marcus',
      quirk: 'Super chilled: waits a lot longer',
      patience: 1.35,
      story: [
        'I am the lifeguard here. Nine years, and I still get sand in my sandwich.',
        "Finn asked me for swimming lessons. A surfer who can't swim! Please don't tell anyone.",
        'Finn swam to the buoy and back today. I cried a bit. You did not see that, okay?',
      ],
    },
    {
      name: 'Luna',
      quirk: 'On holiday: never in a hurry',
      patience: 1.25,
      story: [
        'I came for a week of holiday. That was a month ago. The sunsets keep changing my mind.',
        'I paint every sunset from that bench. Coco says I should show them to people. Me? No way!',
        'My first exhibition is tonight, and the biggest painting is of your restaurant!',
      ],
    },
    {
      name: 'Finn',
      quirk: 'Surfer: hates waiting, pays extra',
      patience: 0.85,
      pay: 1.3,
      story: [
        "Can't stay, dude, the waves are calling! Okay, maybe one more bite.",
        'Between us: I am taking swimming lessons. Every surfer has to start somewhere, right?',
        'I am in the big surf contest! I put your logo on my board. It is my lucky charm.',
      ],
    },
    {
      name: 'Zoe',
      quirk: 'Speed fan: triple tip if you are fast',
      fast: 3,
      story: [
        'I time everything. Your record is good. Can you beat it tomorrow?',
        'I am training for the beach race. Jess trains too, but she always turns up late.',
        'I won the race! Then I ate three meals to celebrate. That was a record as well.',
      ],
    },
    {
      name: 'Walter',
      quirk: 'Storyteller: happy to wait for ages',
      patience: 1.4,
      story: [
        'When I was young there was only one food stall on this beach. It was mine.',
        'My stall had a neon sign, you know. It lit up the whole beach. I still have it somewhere.',
        'I want you to have my old neon sign. This beach should glow again, and you made it happen.',
      ],
    },
    {
      name: 'Penny',
      quirk: 'Food blogger: the review counts twice',
      review: 2,
      story: [
        'Hello! I am just a normal customer. Please ignore the camera. And the notebook.',
        'My post about you got a thousand likes! My mum only clicked on half of them.',
        'I turned down a job in the big city. All the best food is right here, so I am staying.',
      ],
    },
    {
      name: 'Ruby',
      quirk: 'Night owl: pays double in Neon Rush',
      night: 2,
      story: [
        'I only wake up when the sun goes down. The neon lights are my morning coffee.',
        'I study the stars. From this beach you can see Saturn, right above your roof.',
        'I found a new little star! They let me choose the name. I called it Neon Bite.',
      ],
    },
    {
      name: 'Dex',
      quirk: 'DJ: fills the HEAT bar twice as fast',
      heat: 2,
      story: [
        'I listen to everything. Your kitchen has a really good beat, did you know that?',
        'I recorded your sizzle and your bell. With some bass under it, it is a hit!',
        'My song is on the radio! It is called Order Up. You are the drummer, in a way.',
      ],
    },
    {
      name: 'Jess',
      quirk: 'Always late: waits less, double tips',
      patience: 0.8,
      tip: 2,
      story: [
        "Sorry I'm late! Am I late? What day is it?",
        'Zoe gave me a watch. It is very pretty. I never look at it.',
        'I was on time today! For the first time ever! And then your door was still closed.',
      ],
    },
    {
      name: 'Coco',
      quirk: 'Party starter: adds 2 to your combo',
      combo: 2,
      story: [
        'Every day is a party if you bring enough balloons. I always bring enough balloons.',
        "I am planning a secret party for someone. No, I can't tell you who. It starts with a W.",
        'Walter danced all night at his birthday party! He said your food was the best present.',
      ],
    },
    {
      name: 'Captain Theo',
      quirk: 'Sailor: scares the seagull away',
      gull: true,
      story: [
        'Arr! The seagulls fear me. It is the hat. Or perhaps the smell of my boots.',
        'I sailed around the world twice. Still, I always dreamed of a quiet place with good food.',
        'I dropped my anchor for good. This is my harbour now, and you are the crew.',
      ],
    },
    {
      name: 'Benny',
      quirk: 'Pocket money: pays a bit less, adds to your combo',
      pay: 0.85,
      combo: 1,
      story: [
        'I saved my pocket money all week for this. All of it. Even the sticky coin.',
        'I am building a raft. Otto lends me the wood. Nana Bea says I must wear a helmet.',
        'The raft floats! We sailed around the pier. I named it after you.',
      ],
    },
    {
      name: 'Nana Bea',
      quirk: 'Sweet grandma: waits for ages and tips well',
      patience: 1.35,
      tip: 1.5,
      story: [
        'You remind me of my grandson. He never calls either. Eat something, dear!',
        'I knit a scarf for Benny. On a beach. In summer. He wears it anyway, bless him.',
        'I made you an oven glove, dear. There is a little heart on it. That is for you.',
      ],
    },
    {
      name: 'Priya',
      quirk: 'Dancer: fills the HEAT bar faster',
      heat: 1.6,
      story: [
        "I teach dancing on the sand. The hard part is the sand in everyone's shoes.",
        'Otto joined my class! He is very strong and has no rhythm at all. We love him.',
        'Our show was sold out! At the end the whole beach danced. Even the seagulls.',
      ],
    },
    {
      name: 'Otto',
      quirk: 'Strongman: pays extra, never in a hurry',
      pay: 1.15,
      patience: 1.15,
      story: [
        'I can lift a boat. Opening a jar of pickles? That I cannot do.',
        'Priya says I dance like a fridge. A happy fridge! I practise every night.',
        'I danced on stage and nobody laughed! Well, one person. It was me. From joy.',
      ],
    },
    {
      name: 'Amina',
      quirk: 'Star student: triple tip if you are fast',
      fast: 3,
      story: [
        'I study to become a doctor. This is my only break, so please be quick!',
        'Officer Hale tests me with flash cards. He now knows every bone in the foot.',
        'I passed! You may call me Doctor Amina. My first advice: more breaks here!',
      ],
    },
    {
      name: 'Spike',
      quirk: 'Punk rocker: impatient, but tips double',
      patience: 0.85,
      tip: 2,
      story: [
        'Everybody thinks I am scary. I have a rabbit. His name is Buttons.',
        'My band needs a singer. Lily tried. She is seven and louder than all of us.',
        'We played our first concert! Buttons sat in the front row with tiny earmuffs.',
      ],
    },
    {
      name: 'Lily',
      quirk: 'Cheerful kid: adds 2 to your combo',
      combo: 2,
      story: [
        'My tooth fell out right here! The tooth fairy found me even on the beach.',
        "I am the singer of Spike's band now. I only know one song. It is very long.",
        'Everyone sang my song! Mum says I may stay up late. This is the best day.',
      ],
    },
    {
      name: 'Officer Hale',
      quirk: 'Beach patrol: scares the seagull away',
      gull: true,
      story: [
        'I guard this beach. Most crimes here are done by seagulls.',
        'I nearly caught the leader. A big one. He looked me in the eye and laughed.',
        'We made peace, the seagull and I. He salutes me now. I think it is a salute.',
      ],
    },
    {
      name: 'Kenji',
      quirk: 'Marathon runner: triple tip if you are fast',
      fast: 3,
      story: [
        'I run every morning before the sun wakes up. Then I need a very long sit.',
        'Duke raced me on his horse. The horse stopped here for a snack. I won!',
        'I finished the big marathon! The last kilometre I only thought about this place.',
      ],
    },
    {
      name: 'Valentina',
      quirk: 'Opera star: leaves double tips',
      tip: 2,
      story: [
        'I sing in the shower, in the car and in the lift. People have started taking the stairs.',
        'Harpreet drove me to the opera. We sang the whole way. He is a wonderful tenor!',
        'Tonight I sing at the grand opera. Harpreet sings with me. Come, front row!',
      ],
    },
    {
      name: 'Harpreet',
      quirk: 'Taxi driver: hates waiting, pays extra',
      patience: 0.85,
      pay: 1.25,
      story: [
        'Twenty years of driving and I know every shortcut. Except the one to the bank.',
        'Valentina says I have a golden voice. My passengers used to say: please, the radio.',
        'I sang on a real stage! I still drive my taxi. Now people ask me to sing.',
      ],
    },
    {
      name: 'Skye',
      quirk: 'Streamer: the review counts twice',
      review: 2,
      story: [
        'I play games and people watch. My gran calls it a very strange job.',
        'Kofi made the music for my channel. My viewers like it more than me.',
        'One million followers! I showed them your kitchen. They all said: wow.',
      ],
    },
    {
      name: 'Duke',
      quirk: 'Cowboy: relaxed and pays a bit extra',
      patience: 1.2,
      pay: 1.1,
      story: [
        'I rode here from very far away. My horse chose the way. She likes the sea.',
        "My horse only has eyes for Ingrid's snow sculptures. Now she wants a carrot nose.",
        'I bought a little ranch behind the dunes. My horse picked it. It has a sea view.',
      ],
    },
    {
      name: 'Ingrid',
      quirk: 'From the snowy north: waits a lot longer',
      patience: 1.35,
      story: [
        'At home it is dark until noon. Here the sun even shines on my toes!',
        'I build snowmen out of sand now. Kofi put his sunglasses on one. Very cool.',
        'I sent my family a photo of the beach. They all arrive on Friday. All forty.',
      ],
    },
    {
      name: 'Kofi',
      quirk: 'Drummer: fills the HEAT bar twice as fast',
      heat: 2,
      story: [
        'I drum on everything. Tables, buckets, my own knees. Sorry about your counter.',
        'Skye asked me for a song. I used the sound of the waves. And one angry crab.',
        'People hum my song on the beach! The crab gets half of the fame.',
      ],
    },
    {
      name: 'Professor Quill',
      quirk: 'Deep in thought: happy to wait for ages',
      patience: 1.45,
      story: [
        'I am writing a book about happiness. Page one took me nine years.',
        'Ingrid asked how it ends. I had never thought about that. So I came here to think.',
        'The book is done! The last line is: go where they know your name. That is here.',
      ],
    },
    {
      name: 'Mei',
      quirk: 'Painter: leaves double tips',
      tip: 2,
      story: [
        'I paint people when they do not notice. You frown when you work. It is charming.',
        'Hugo and I had a painting contest. We both painted your restaurant!',
        'Our pictures hang in a museum! Side by side. Yours is the one with the crowd.',
      ],
    },
    {
      name: 'Rocky',
      quirk: 'Boxer: pays extra, fills the HEAT bar',
      pay: 1.15,
      heat: 1.4,
      story: [
        'I have won thirty fights. I am still afraid of the dentist. Tell nobody.',
        'Tilly came to my training. She told me to smile more. My punches got better!',
        'I am the world champion! I thanked Tilly, my mum and this restaurant.',
      ],
    },
    {
      name: 'Tilly',
      quirk: 'Birthday girl: adds 2 to your combo',
      combo: 2,
      story: [
        'Today is my birthday. Yesterday too. I think tomorrow looks good as well.',
        'Rocky gave me a pair of boxing gloves. They are bigger than my head!',
        'My real birthday came and everybody was there. I blew out all the candles!',
      ],
    },
    {
      name: 'Salma',
      quirk: 'Writer: the review counts twice',
      review: 2,
      story: [
        'I am writing a detective story. The clue is always hidden in a restaurant.',
        'Mei drew the cover for my book. The thief looks a little like a seagull.',
        'My book is in every shop window! Page one: it all began at this counter.',
      ],
    },
    {
      name: 'Pirate Pete',
      quirk: 'Pirate: scares the seagull away',
      gull: true,
      story: [
        'I have a treasure map. I spilled something on it. Now the X is a big brown blob.',
        'Nina showed me how to walk on my toes. Very useful for a pirate! Nobody hears me.',
        'I found the treasure! A box full of old photos of this beach. Best gold there is.',
      ],
    },
    {
      name: 'Nina',
      quirk: 'Ballerina: triple tip if you are fast',
      fast: 3,
      story: [
        'I dance eight hours a day. My feet have asked for a holiday.',
        'Pirate Pete came to my show and cried. Then he said it was the wind. Indoors.',
        'I got the main part! Swan number one. I will wave at you from the stage.',
      ],
    },
    {
      name: 'Hugo',
      quirk: 'Artist: never in a hurry, tips well',
      patience: 1.25,
      tip: 1.4,
      story: [
        'I have painted the same boat for six months. Last week it sailed away.',
        'Zara asked for a portrait. She wants a bigger crown on it. Much bigger.',
        'I sold the portrait! No, wait. I gave it to Zara. Her smile was worth more.',
      ],
    },
    {
      name: 'Zara',
      quirk: 'Queen for a day: pays extra',
      pay: 1.25,
      story: [
        'I won this crown at the fair. I have not taken it off for three weeks.',
        'Being a queen is hard work. Everyone waves. My arm hurts. Please keep waving.',
        'I opened a library for the kids of the beach. That is what queens are for.',
      ],
    },
    {
      name: 'Grandpa Joe',
      quirk: 'Fisherman: happy to wait for ages',
      patience: 1.45,
      story: [
        'I have fished here for fifty years. The fish know me. They wave.',
        'Leo asked me where the sea ends. We are going to find out on Sunday. By boat.',
        'We did not find the end. We found a whale! Leo says that is much better.',
      ],
    },
    {
      name: 'Stella',
      quirk: 'Astronaut: pays double in Neon Rush',
      night: 2,
      story: [
        'From space this beach is one tiny light. I always look for it.',
        'I grow a tomato plant for the space station. Leo writes down every leaf.',
        'I go to the moon in May! There is a photo of this place in my helmet.',
      ],
    },
    {
      name: 'Leo',
      quirk: 'Bookworm: waits a lot longer',
      patience: 1.35,
      story: [
        'I have read every book in school. Now I read the menus. Yours is a good one.',
        'Grandpa Joe tells stories that are in no book. So I am writing them down.',
        'Our book is finished! Grandpa Joe drew the whale. It looks like a potato.',
      ],
    },
    {
      name: 'Bianca',
      quirk: 'Tennis ace: triple tip if you are fast',
      fast: 3,
      story: [
        'My serve is the fastest on the beach. Yours is not bad either!',
        'I lost a match to Stella. She said gravity is easy after space. No fair!',
        'I won the golden cup! It is on my shelf, next to your napkin.',
      ],
    },
    {
      name: 'Hiro',
      quirk: 'Gamer: adds 2 to your combo',
      combo: 2,
      story: [
        'I once played for a whole day. When I came out, it was a different day.',
        'Olga says fresh air has great graphics. I must admit: she is right.',
        'I made my own game! It is about a busy chef on a beach. Guess who.',
      ],
    },
    {
      name: 'Olga',
      quirk: 'Gardener: tips well and likes to wait',
      patience: 1.2,
      tip: 1.5,
      story: [
        'I talk to my flowers. The sunflower is a terrible gossip.',
        'Hiro planted a cactus and named it Player One. He waters it with a tiny spoon.',
        'My garden won first prize! I planted a row just for you, next to the gate.',
      ],
    },
    {
      name: 'Magnus',
      quirk: 'Viking: scares the seagull away',
      gull: true,
      story: [
        'My beard has its own comb. And its own birthday. It is older than my car.',
        'Fatou wants to braid my beard for the parade. I said no. Then I said maybe.',
        'My beard won the parade! Fatou put flowers in it. The bees are very happy.',
      ],
    },
    {
      name: 'Fatou',
      quirk: 'Fashion star: leaves double tips',
      tip: 2,
      story: [
        'I sew all my clothes myself. This scarf used to be a curtain. Shh!',
        'I made a cape for Magnus. He runs along the beach in it. He is so happy.',
        'My fashion show is tonight! Everybody walks: Magnus, Wanda, even the crab.',
      ],
    },
    {
      name: 'Rio',
      quirk: 'Football fan: fills the HEAT bar twice as fast',
      heat: 2,
      story: [
        'My team has not won since I was born. I am sure it is not my fault.',
        'Milo is our new keeper. He is small, but the ball is afraid of him.',
        'We won the cup! I lost my voice. I am whispering this to you. Goal!',
      ],
    },
    {
      name: 'Wanda',
      quirk: 'Witch: pays double in Neon Rush',
      night: 2,
      story: [
        'I am a real witch. My broom is being repaired. That is why I took the bus.',
        "I read Santiago's future in a cup. It said: more music. So he bought a guitar.",
        'My best spell? I wished for a place with good friends. And look around you!',
      ],
    },
    {
      name: 'Milo',
      quirk: 'King of the sandcastle: adds to your combo',
      combo: 1,
      pay: 1.05,
      story: [
        'I am the king of the sandcastle. The sea attacks every evening at six.',
        'Rio taught me to dive for the ball. Now I dive for everything. Even crumbs.',
        'My castle survived the night! We built a wall together. All of us did.',
      ],
    },
    {
      name: 'Santiago',
      quirk: 'Musician: fills the HEAT bar, tips well',
      heat: 1.5,
      tip: 1.4,
      story: [
        'I play the trumpet. My neighbours gave me a gift: a house far away.',
        'Wanda told me to buy a guitar. The neighbours sent her flowers.',
        'I wrote a song about this beach. The chorus is just your name. Very catchy.',
      ],
    },
    {
      name: 'Sam',
      quirk: 'Postman: always in a rush, pays extra',
      patience: 0.85,
      pay: 1.3,
      story: [
        'I deliver every letter on this beach. Most of them are for the seagulls. Long story.',
        'Aisha gave me a jar of honey for every street I cycle. My bag is very sticky now.',
        'I brought you a letter today. It is from me. It says: best food in town!',
      ],
    },
    {
      name: 'Aisha',
      quirk: 'Beekeeper: sweet and patient, tips well',
      patience: 1.2,
      tip: 1.5,
      story: [
        'My bees say hello. Well, they say bzzz. It is mostly the same thing.',
        'Bruno bakes with my honey now. The bees are very proud. They told me so.',
        'I named a queen bee after your restaurant. She is the best one I have ever had.',
      ],
    },
    {
      name: 'Bruno',
      quirk: 'Retired baker: happy to wait for ages',
      patience: 1.4,
      story: [
        'Forty years I got up at four. Now I sleep until five. What a life!',
        'Pia follows me everywhere with her notebook. She thinks I am hiding a secret recipe.',
        'Pia was right. I was hiding one. Here, take it. You have earned it.',
      ],
    },
    {
      name: 'Pia',
      quirk: 'Little detective: adds 2 to your combo',
      combo: 2,
      story: [
        'Somebody ate the last cookie. I have three suspects. You are one of them.',
        'I followed Bruno for a week. He walks, he naps, he hums. Very suspicious.',
        'Case closed! Sam ate the cookie. Bruno gave me his hat for solving it.',
      ],
    },
    {
      name: 'Tomas',
      quirk: 'Bus driver: triple tip if you are fast',
      fast: 3,
      story: [
        'My bus leaves in six minutes. It always leaves in six minutes.',
        'Noor says flying is quicker. I said: can your plane stop at the bakery?',
        'I won driver of the year! The prize was a bus ticket. I laughed all day.',
      ],
    },
    {
      name: 'Noor',
      quirk: 'Pilot: pays double in Neon Rush',
      night: 2,
      story: [
        'From up there your sign is the first thing I see. Then I know I am home.',
        'I took Greta flying for her birthday. She asked me to go upside down. Twice.',
        'I have seen forty countries. Nobody anywhere makes it the way you do.',
      ],
    },
    {
      name: 'Greta',
      quirk: 'Biker grandma: impatient, but tips double',
      patience: 0.85,
      tip: 2,
      story: [
        'That is my motorbike outside. Yes, the pink one. No, you may not.',
        'Jamal asked if I knit. I do. I knitted a cover for my motorbike.',
        'I rode all along the coast and back. Nothing tasted as good as home.',
      ],
    },
    {
      name: 'Jamal',
      quirk: 'Basketball star: fills the HEAT bar twice as fast',
      heat: 2,
      story: [
        'I throw a hundred balls every morning. The seagulls keep the score.',
        'Tomas lets the whole team ride for free if we sing. We are terrible singers.',
        'We won the final! I told them my secret: dinner here, every single night.',
      ],
    },
    {
      name: 'Lucia',
      quirk: 'Animal doctor: tips well and likes to wait',
      tip: 1.5,
      patience: 1.15,
      story: [
        'I patched up a seagull today. He said thank you by taking my sandwich.',
        "Oscar's rabbit has the hiccups. It makes his magic tricks very surprising.",
        'The seagull came back. He brought me a shell. I cried into my apron.',
      ],
    },
    {
      name: 'Oscar',
      quirk: 'Magician: pays extra when it pleases him',
      pay: 1.25,
      story: [
        'Pick a card. Any card. Was it the menu? It was the menu!',
        "I made Baxter's wrench vanish. I still do not know where it went.",
        'Tonight I did my greatest trick: a full house! They all came from your place.',
      ],
    },
    {
      name: 'Yuki',
      quirk: 'Kite maker: waits a lot longer',
      patience: 1.35,
      story: [
        'The wind was perfect this morning. My kite is now in another town.',
        'Lucia found my kite. A family of ducks is living in it. They may keep it.',
        'Look up when you close tonight. The big one with your logo is mine.',
      ],
    },
    {
      name: 'Baxter',
      quirk: 'Plumber: hates waiting, pays extra',
      patience: 0.85,
      pay: 1.3,
      story: [
        'If it drips, I fix it. If it does not drip, I wait a little.',
        "I found my wrench! It was inside Oscar's hat, next to a very calm rabbit.",
        'I checked all your pipes while you were cooking. No charge. You feed me well.',
      ],
    },
    {
      name: 'Maya',
      quirk: 'Diver: scares the seagull away',
      gull: true,
      story: [
        'There is an octopus under the pier. She waves. I wave back. We are friends.',
        'Arlo and I pulled three bicycles out of the sea. One still works!',
        'We found an old bell down there. I think it should hang above your door.',
      ],
    },
    {
      name: 'Emil',
      quirk: 'Clockmaker: triple tip if you are fast',
      fast: 3,
      story: [
        'You served that man in nine seconds. I know, because I know everything in seconds.',
        'Bonnie put an engine in my clock. It is now four minutes ahead of everybody.',
        'I made you a clock. It has no numbers. It just says: time to eat.',
      ],
    },
    {
      name: 'Bonnie',
      quirk: 'Mechanic: fills the HEAT bar faster',
      heat: 1.6,
      story: [
        'I can hear what is wrong with any engine. Yours just needs more customers.',
        'Emil brought me a clock to fix. I gave it wheels. He was very quiet.',
        'My race car is finished! It is fast, it is red, and it smells like your kitchen.',
      ],
    },
    {
      name: 'Arlo',
      quirk: 'Beach cleaner: the review counts twice',
      review: 2,
      story: [
        'I pick up what others drop. Yesterday it was a whole piano.',
        'Maya cleans below the water and I clean above it. We meet in the middle.',
        'The beach won a prize for being so clean! I put your bin in my speech.',
      ],
    },
  ],
  /* Teams of four who know each other (their stories mention one another). Every restaurant gets three teams: two of the
     first twelve and one of the last four, mixed so that the restaurants next to each other never share anybody. */
  TEAMS: [
    [0, 5, 2, 10],
    [1, 3, 4, 9],
    [6, 7, 8, 11],
    [12, 13, 14, 15],
    [16, 17, 18, 19],
    [20, 21, 22, 23],
    [24, 25, 26, 27],
    [28, 29, 30, 31],
    [32, 33, 34, 35],
    [36, 37, 38, 39],
    [40, 41, 42, 43],
    [44, 45, 46, 47],
    [48, 49, 50, 51],
    [52, 53, 54, 55],
    [56, 57, 58, 59],
    [60, 61, 62, 63],
  ],
  SHOPS: [
    'hotdog',
    'donut',
    'pizza',
    'beach',
    'taco',
    'ramen',
    'sushi',
    'crepe',
    'waffle',
    'kebab',
    'dumpling',
    'pho',
    'curry',
    'fishchips',
    'bbq',
    'paella',
    'icecream',
  ], // from cheap to dear
  here(shop = Save.data.shop) {
    const n = Math.max(0, this.SHOPS.indexOf(shop)),
      k = n % 6,
      lap = Math.floor(n / 6),
      one = this.TEAMS[2 * k],
      two = this.TEAMS[(2 * k + 1 + 2 * lap) % 12],
      three = this.TEAMS[12 + (n % 4)];
    return one.concat(two).concat(three);
  },
  /* visits per person in one restaurant. Older saves had one list for all restaurants: everyone keeps their hearts in the restaurants they live in. */
  book(shop = Save.data.shop) {
    const d = Save.data;
    if (!d.pals) {
      d.pals = {};
      const old = d.friends || {},
        told = d.heard || {},
        heard = {};
      for (const s of d.owned) {
        const b = (d.pals[s] = {});
        for (const i of this.here(s))
          if (old[i]) {
            b[i] = old[i];
            if (told['p' + i]) heard[`${s}_${i}`] = told['p' + i];
          }
      }
      d.heard = heard;
    }
    const all = d.pals;
    return (all[shop] = all[shop] || {});
  },
  /* a new chapter of their story is waiting (Save.data.heard: how many you have read) */
  fresh(who) {
    this.book();
    return this.hearts(who) > ((Save.data.heard || {})[`${Save.data.shop}_${who}`] || 0);
  },
  news() {
    return this.here().some(i => this.fresh(i));
  },
  read(who) {
    if (!this.fresh(who)) return;
    const h = (Save.data.heard = Save.data.heard || {});
    h[`${Save.data.shop}_${who}`] = this.hearts(who);
    Save.write();
  },
  STEPS: [3, 8, 15], // visits needed for 1, 2 and 3 hearts
  GIFTS: [10, 30, 80], // coins they give you at each new heart
  visits(who) {
    return this.book()[who] || 0;
  },
  hearts(who) {
    return this.STEPS.filter(n => this.visits(who) >= n).length;
  },
  /* best friends in all your restaurants together */
  best() {
    this.book();
    let n = 0;
    for (const b of Object.values(Save.data.pals)) n += Object.values(b).filter(v => v >= this.STEPS[2]).length;
    return n;
  },
  /* A happy visit. Returns the gift if this one earned a new heart, else 0. */
  visit(who) {
    const f = this.book(),
      was = this.hearts(who);
    f[who] = (f[who] || 0) + 1;
    return this.hearts(who) > was ? this.GIFTS[was] : 0;
  },
  /* Deal people like cards, so two of the same never queue together. */
  queue: [],
  recent: [],
  at: '',
  deal() {
    if (this.at !== Save.data.shop) {
      this.at = Save.data.shop;
      this.queue = [];
      this.recent = [];
    }
    if (!this.queue.length)
      this.queue = [
        ...this.recent,
        ...this.here()
          .filter(i => !this.recent.includes(i))
          .sort(() => Math.random() - 0.5),
      ];
    const who = this.queue.pop();
    this.recent = [who, ...this.recent].slice(0, 5);
    return who;
  },
};
