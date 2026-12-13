package com.example.model

enum class ModelCategory(val label: String, val bridgeKey: String, val isHumanoidDefault: Boolean) {
  CHARACTER("Characters", "character", true),
  CARTOON("Cartoon", "cartoon", true),
  ANIMAL("Animals", "animal", false),
  PLANT("Plants", "plant", false),
  NATURE("Nature", "nature", false),
  BUILDING("Buildings", "building", false),
  VEHICLE("Vehicles", "vehicle", false),
  PROP("Props", "prop", false),
  SCIFI("Sci-Fi", "scifi", false),
  FOOD("Food & Art", "food", false),
}

enum class AnimationCategory(val label: String, val familyKey: String) {
  IDLE("Idle", "idle"),
  WALK("Walk", "walk"),
  RUN("Run", "run"),
  JUMP("Jump", "jump"),
  DANCE("Dance", "dance"),
  TALK("Talk & Face", "talk"),
  GESTURE("Gestures", "gesture"),
  ACTION("Action", "action"),
  SPORTS("Sports", "sports"),
  CREATURE_OBJECT("Nature & Object", "object"),
}

data class ModelCatalogEntry(
  val id: String,
  val name: String,
  val category: ModelCategory,
  val subType: String,
  val seed: Int,
  val isHumanoid: Boolean,
)

data class AnimationCatalogEntry(
  val id: String,
  val name: String,
  val category: AnimationCategory,
  val motionFamily: String,
  val seed: Int,
  val speed: Float,
  val amplitude: Float,
  val bounce: Float,
  val armLift: Float,
  val legStride: Float,
  val twist: Float,
)

object StudioCatalog {

  private val modelBlueprints: Map<ModelCategory, Pair<List<Pair<String, String>>, List<String>>> = mapOf(
    ModelCategory.CHARACTER to (
      listOf(
        "Nisha Traditional" to "kurti",
        "Nisha Modern" to "casual",
        "Cyber Knight" to "armor",
        "Space Astronaut" to "suit",
        "Shadow Ninja" to "ninja",
        "Arcane Wizard" to "robe",
        "Royal Explorer" to "coat",
        "Street Dancer" to "hoodie",
        "Mecha Pilot" to "pilot",
        "Classical Sage" to "dhoti",
      ) to listOf(
        "Classic", "Crimson", "Emerald", "Obsidian", "Golden",
        "Hologram", "Frost", "Solar", "Neon", "Royal"
      )
    ),
    ModelCategory.CARTOON to (
      listOf(
        "Chibi Hero" to "chibi",
        "Toon Robot" to "bot",
        "Bubble Alien" to "alien",
        "Dino Kid" to "dino",
        "Panda Mascot" to "panda",
        "Wizard Imp" to "imp",
        "Slime Knight" to "slime",
        "Bunny Toon" to "bunny",
        "Pumpkin Pal" to "pumpkin",
        "Star Buddy" to "star",
      ) to listOf(
        "Happy", "Mint", "Berry", "Sunny", "Aqua",
        "Candy", "Cosmic", "Plum", "Lime", "Coral"
      )
    ),
    ModelCategory.ANIMAL to (
      listOf(
        "Bengal Tiger" to "quadruped",
        "African Elephant" to "elephant",
        "Golden Eagle" to "bird",
        "Great Shark" to "fish",
        "Fire Dragon" to "dragon",
        "Arctic Wolf" to "quadruped",
        "Forest Deer" to "deer",
        "Emperor Penguin" to "penguin",
        "Sea Turtle" to "turtle",
        "Sky Phoenix" to "bird",
      ) to listOf(
        "Wild", "Snow", "Shadow", "Golden", "Jade",
        "Crimson", "Azure", "Sand", "Spirit", "Obsidian"
      )
    ),
    ModelCategory.PLANT to (
      listOf(
        "Banyan Tree" to "broadtree",
        "Pine Evergreen" to "pine",
        "Tropical Palm" to "palm",
        "Cherry Blossom" to "blossom",
        "Desert Cactus" to "cactus",
        "Sacred Lotus" to "lotus",
        "Giant Sunflower" to "flower",
        "Bamboo Cluster" to "bamboo",
        "Mystic Mushroom" to "mushroom",
        "Ancient Bonsai" to "bonsai",
      ) to listOf(
        "Spring", "Autumn", "Emerald", "Neon", "Frost",
        "Sunset", "Moss", "Dew", "Twilight", "Bloom"
      )
    ),
    ModelCategory.NATURE to (
      listOf(
        "Alpine Peak" to "mountain",
        "Volcano Crater" to "volcano",
        "Crystal Cluster" to "crystal",
        "Floating Island" to "island",
        "Ringed Planet" to "planet",
        "Iceberg Glacier" to "glacier",
        "Canyon Arch" to "arch",
        "Boulder Cairn" to "rock",
        "Storm Cloud" to "cloud",
        "Coral Reef" to "reef",
      ) to listOf(
        "Granite", "Amethyst", "Emerald", "Amber", "Arctic",
        "Basalt", "Cobalt", "Rose", "Jade", "Obsidian"
      )
    ),
    ModelCategory.BUILDING to (
      listOf(
        "Glass Skyscraper" to "tower",
        "Temple Shikhar" to "temple",
        "Marble Dome" to "dome",
        "Cozy Cottage" to "house",
        "Medieval Castle" to "castle",
        "Zen Pagoda" to "pagoda",
        "Coastal Lighthouse" to "lighthouse",
        "Stone Windmill" to "windmill",
        "Ancient Pyramid" to "pyramid",
        "Sci-Fi Spire" to "spire",
      ) to listOf(
        "Daylight", "Sandstone", "Marble", "Slate", "Cyber",
        "Terracotta", "Ivory", "Bronze", "Granite", "Glass"
      )
    ),
    ModelCategory.VEHICLE to (
      listOf(
        "Sports Coupe" to "car",
        "Offroad SUV" to "suv",
        "Star Spaceship" to "spaceship",
        "Quad Drone" to "drone",
        "Jet Fighter" to "plane",
        "Chopper Heli" to "helicopter",
        "Space Rocket" to "rocket",
        "Ocean Sailboat" to "boat",
        "Speed Train" to "train",
        "Hover Bike" to "bike",
      ) to listOf(
        "Turbo", "Stealth", "Chrome", "Racing", "Solar",
        "Crimson", "Cobalt", "Titanium", "Lime", "Midnight"
      )
    ),
    ModelCategory.PROP to (
      listOf(
        "Royal Throne" to "chair",
        "Treasure Chest" to "chest",
        "Paladin Sword" to "sword",
        "Arcane Staff" to "staff",
        "Acoustic Guitar" to "guitar",
        "Champion Trophy" to "trophy",
        "Street Lantern" to "lamp",
        "Holo Projector" to "projector",
        "Wooden Barrel" to "barrel",
        "Studio Desk" to "table",
      ) to listOf(
        "Oak", "Silver", "Gold", "Ruby", "Sapphire",
        "Copper", "Ivory", "Shadow", "Emerald", "Bronze"
      )
    ),
    ModelCategory.SCIFI to (
      listOf(
        "Mech Walker" to "mech",
        "Sentry Turret" to "turret",
        "Warp Portal" to "portal",
        "Plasma Core" to "core",
        "Holo Terminal" to "terminal",
        "Orbit Satellite" to "satellite",
        "Cryo Chamber" to "pod",
        "Shield Pylon" to "pylon",
        "Fusion Reactor" to "reactor",
        "Hover Droid" to "droid",
      ) to listOf(
        "MK-I", "MK-II", "Quantum", "Ion", "Hyper",
        "Apex", "Nova", "Pulse", "Omega", "Prime"
      )
    ),
    ModelCategory.FOOD to (
      listOf(
        "Birthday Cake" to "cake",
        "Double Burger" to "burger",
        "Donut Glaze" to "donut",
        "Ice Cream Cone" to "icecream",
        "Ceramic Teapot" to "teapot",
        "Royal Crown" to "crown",
        "Faceted Gem" to "gem",
        "World Globe" to "globe",
        "Coffee Mug" to "cup",
        "Chess King" to "chess",
      ) to listOf(
        "Classic", "Berry", "Caramel", "Matcha", "Gold",
        "Choco", "Vanilla", "Ruby", "Mint", "Crystal"
      )
    ),
  )

  private val animBlueprints: Map<AnimationCategory, Pair<List<String>, List<String>>> = mapOf(
    AnimationCategory.IDLE to (
      listOf(
        "Calm Breath", "Hero Stance", "Confident Sway", "Alert Guard", "Meditation Float",
        "Shy Shift", "Look Around", "Relaxed Lean", "Power Charge", "Royal Poise"
      ) to listOf("Slow", "Steady", "Gentle", "Alert", "Deep", "Breezy", "Focused", "Soft", "Pulse", "Zen")
    ),
    AnimationCategory.WALK to (
      listOf(
        "Casual Walk", "Brisk Stride", "Runway Catwalk", "Stealth Sneak", "Happy Skip",
        "Soldier March", "Heavy Stomp", "Moonwalk Slide", "Backwards Step", "Jaunty Stroll"
      ) to listOf("Natural", "Brisk", "Smooth", "Compact", "Wide", "Light", "Firm", "Groovy", "Careful", "Rhythmic")
    ),
    AnimationCategory.RUN to (
      listOf(
        "Morning Jog", "Full Sprint", "Ninja Dash", "Hurdle Run", "ZigZag Evade",
        "Hero Charge", "Power Stride", "Speed Skim", "Escape Dash", "Relay Run"
      ) to listOf("Fast", "Turbo", "Agile", "Low", "High-Knee", "Burst", "Steady", "Dynamic", "Rapid", "Hyper")
    ),
    AnimationCategory.JUMP to (
      listOf(
        "High Leap", "Double Hop", "Back Tuck", "Victory Jump", "Star Jump",
        "Parkour Vault", "Spring Bounce", "Air Hover", "Side Hop", "Landing Roll"
      ) to listOf("High", "Quick", "Elastic", "Float", "Burst", "Clean", "Acrobatic", "Light", "Sharp", "Arc")
    ),
    AnimationCategory.DANCE to (
      listOf(
        "Bollywood Groove", "Hip-Hop Bounce", "Robot Pop", "Salsa Sway", "Spin Twirl",
        "Disco Point", "Party Clap", "Victory Boogie", "Shuffle Step", "Ballet Sway"
      ) to listOf("Upbeat", "Funky", "Crisp", "Flowing", "Energetic", "Retro", "Smooth", "Festive", "Sync", "Freestyle")
    ),
    AnimationCategory.TALK to (
      listOf(
        "Friendly Explain", "Excited Pitch", "Calm Story", "Debate Gesture", "Nod Agree",
        "Head Shake", "Happy Laugh", "Thoughtful Chin", "Present Slide", "Hologram Greeting"
      ) to listOf("Warm", "Expressive", "Clear", "Animated", "Polite", "Lively", "Soft", "Dynamic", "Focused", "Natural")
    ),
    AnimationCategory.GESTURE to (
      listOf(
        "Namaste Bow", "Royal Wave", "Two-Hand Wave", "Crisp Salute", "Thumbs Up",
        "Victory Sign", "Point Forward", "Beckon Come", "Applause Clap", "Open Welcome"
      ) to listOf("Gracious", "High", "Wide", "Quick", "Warm", "Cheerful", "Direct", "Gentle", "Hearty", "Proud")
    ),
    AnimationCategory.ACTION to (
      listOf(
        "Sword Slash", "Uppercut Punch", "Roundhouse Kick", "Shield Block", "Bow Draw",
        "Magic Cast", "Energy Blast", "Quick Dodge", "Katana Draw", "Hero Pose"
      ) to listOf("Fierce", "Swift", "Heavy", "Arcane", "Sharp", "Combo", "Combo-2", "Charged", "Counter", "Strike")
    ),
    AnimationCategory.SPORTS to (
      listOf(
        "Deep Squat", "Jumping Jack", "Cricket Swing", "Golf Drive", "Baseball Pitch",
        "Basketball Shot", "Yoga Tree", "Boxing Jab", "Tennis Serve", "Warmup Stretch"
      ) to listOf("Rep-1", "Power", "Balanced", "Fast", "Pro", "Form", "Zen", "Combo", "High", "Easy")
    ),
    AnimationCategory.CREATURE_OBJECT to (
      listOf(
        "Wind Sway", "Wing Flap", "Turntable Spin", "Hover Bob", "Quadruped Trot",
        "Tail Wag", "Orbit Pulse", "Wave Ripple", "Engine Shake", "Bloom Open"
      ) to listOf("Breeze", "Strong", "Steady", "Float", "Swift", "Playful", "Cosmic", "Ocean", "Idle", "Cycle")
    ),
  )

  val models: List<ModelCatalogEntry> by lazy {
    val list = ArrayList<ModelCatalogEntry>(1000)
    var index = 1
    ModelCategory.entries.forEach { cat ->
      val (archetypes, variants) = modelBlueprints.getValue(cat)
      archetypes.forEachIndexed { aIdx, (baseName, subType) ->
        variants.forEachIndexed { vIdx, variant ->
          val seed = (cat.ordinal + 1) * 10000 + aIdx * 100 + vIdx * 7 + 13
          val displayName = if (index == 1) "Nisha Hologram Base" else "$variant $baseName"
          list.add(
            ModelCatalogEntry(
              id = "mdl_${cat.bridgeKey}_${index}",
              name = displayName,
              category = cat,
              subType = subType,
              seed = seed,
              isHumanoid = cat.isHumanoidDefault,
            )
          )
          index++
        }
      }
    }
    list
  }

  val animations: List<AnimationCatalogEntry> by lazy {
    val list = ArrayList<AnimationCatalogEntry>(1000)
    var index = 1
    AnimationCategory.entries.forEach { cat ->
      val (bases, modifiers) = animBlueprints.getValue(cat)
      bases.forEachIndexed { bIdx, base ->
        modifiers.forEachIndexed { mIdx, mod ->
          val seed = (cat.ordinal + 1) * 10000 + bIdx * 100 + mIdx * 11 + 5
          val speed = (0.75f + ((mIdx % 5) * 0.18f)).coerceIn(0.5f, 2.2f)
          val amplitude = 0.7f + ((bIdx % 4) * 0.18f) + ((mIdx % 3) * 0.12f)
          val bounce = if (cat == AnimationCategory.JUMP || cat == AnimationCategory.RUN || cat == AnimationCategory.DANCE) {
            0.04f + (mIdx % 5) * 0.015f
          } else {
            0.005f + (mIdx % 4) * 0.004f
          }
          val armLift = 0.35f + ((bIdx + mIdx) % 6) * 0.25f
          val legStride = if (cat == AnimationCategory.WALK || cat == AnimationCategory.RUN || cat == AnimationCategory.SPORTS) {
            0.45f + (mIdx % 5) * 0.12f
          } else {
            0.12f + (mIdx % 3) * 0.08f
          }
          val twist = 0.08f + ((bIdx * 3 + mIdx) % 5) * 0.06f

          list.add(
            AnimationCatalogEntry(
              id = "anm_${cat.familyKey}_${index}",
              name = "$mod $base",
              category = cat,
              motionFamily = cat.familyKey,
              seed = seed,
              speed = speed,
              amplitude = amplitude,
              bounce = bounce,
              armLift = armLift,
              legStride = legStride,
              twist = twist,
            )
          )
          index++
        }
      }
    }
    list
  }
}
