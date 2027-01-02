# Google Play: what to type and upload

Everything here matches the newest version of the game. If the game gets ads, purchases or internet features later, the answers in steps 3 and 4 must change.

## 1. Create the app
| Question | Answer |
|---|---|
| App name | Neon Bites |
| Default language | English |
| App or game | Game |
| Free or paid | Free (a free game can't be made paid later) |

## 2. Main store listing
**Short description** (80 characters at most)

```
Cook, serve and grow from one hot dog stand to 17 beach restaurants!
```

**Full description**

```
Fire up the grill, the beach is hungry!

Neon Bites is a fast, colourful cooking game by the sea. Cook the food, add the toppings each customer asks for, pour the drinks, and drag everything to the right person before their patience runs out. Serve quickly to build a combo and fill the heat bar for a fever of double tips.

START SMALL, GROW BIG
Begin with one little hot dog stand and save up for 17 restaurants around a sunny seaside town: donuts, pizza, burgers, tacos, ramen, sushi, crepes, waffles, kebabs, dumplings, pho, curry, fish and chips, BBQ, paella and ice cream. Each one has its own kitchen, its own food and its own song.

BEAT THE NEON RUSH
At the end of every shift the sun goes down, the beach lights up in neon, and every order pays 50% more.

MEET THE REGULARS
Get to know customers with their own habits and stories. Treat them well and they become friends. Watch out for the rude ones, the strict food critic, the boss, and a very cheeky seagull!

MAKE IT YOURS
- Upgrades for every restaurant
- Kitchen styles from candy to galaxy to royal gold
- Missions, daily gifts and achievements
- Easy, Medium and Hard
- Hidden codes and surprises to find

PLAY ANYWHERE
No internet needed. No ads. No purchases.
```

**Pictures**
| Box | File |
|---|---|
| App icon | `pictures/icon-512.png` |
| Feature graphic | `pictures/banner-1024x500.png` |
| Phone screenshots | all 8 files in `screenshots/`, in number order |
| 7-inch and 10-inch tablet screenshots | the same 8 files |

**Category:** Game, then Simulation. **Contact email:** one you don't mind being public, because Google shows it on the store page.

## 3. App content forms
| Form | Answer |
|---|---|
| Privacy policy | `https://github.com/Neon-Bites/neon-bites/blob/main/PRIVACY.md` |
| App access | Everything is available without special access |
| Ads | No, my app does not contain ads |
| Data safety | Does your app collect or share any of the required user data types? **No** |
| Advertising ID | No |
| Government app, financial features, health | No / none of these |
| Target audience | 13 and over (tick 13-15, 16-17 and 18+) |
| News app | No |

**About the age question:** the game looks bright and cartoony, so Google may ask whether it could appeal to children. Answer honestly. If you also pick an age group under 13, the game must follow Google's extra rules for families.

## 4. Content rating
Choose the **Game** category and answer the questions. For this version:
- Violence, blood, scary content, sexual content, nudity, bad language, drugs, alcohol, tobacco: **No**
- Gambling, or paying real money for random items: **No**
- Players talking to each other, sharing content or sharing their location: **No**
- Buying digital things with real money: **No**

Some customers are rude, but only in a mild, jokey way, with no swearing.

## 5. Upload the game
1. Go to **Test and release > Testing > Closed testing** and create a track.
2. Create a release and accept **Play App Signing** when it is offered.
3. Upload `NeonBites-Play.aab`.
4. Release notes:

```
The first version of Neon Bites on Google Play. Welcome to the beach!
```

5. Add your testers' Google account emails, or a Google Group, and send the testers the link Google gives you.

New personal accounts need at least 12 testers who stay in the test for 14 days in a row before they can apply for production.

**Good to know:** with Play App Signing, Google signs the game with its own key. Someone who installed the APK from GitHub must uninstall it before installing the Google Play version, and loses their saved game. To avoid that, choose to use your own key (`neonbites.keystore`) during the Play App Signing step, before the first release goes out.
