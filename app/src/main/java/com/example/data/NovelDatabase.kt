package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [NovelEntity::class, ReadingProgressEntity::class], version = 2, exportSchema = false)
abstract class NovelDatabase : RoomDatabase() {
    abstract fun novelDao(): NovelDao

    companion object {
        @Volatile
        private var INSTANCE: NovelDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): NovelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NovelDatabase::class.java,
                    "novel_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(NovelDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class NovelDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.novelDao())
                }
            }
        }

        private suspend fun populateDatabase(novelDao: NovelDao) {
            val novels = listOf(
                NovelEntity(
                    id = "1",
                    title = "The Whispering Codex",
                    author = "Alistair Sterling",
                    description = "In the sun-bleached silent libraries of Eldoria, an apprentice librarian uncovers an ancient codex that speaks in riddles and whispers forgotten star coordinates. Each line read reveals forbidden secrets of the sky, but attracts the gaze of the eternal watchers who seal the boundaries of reality.",
                    content = """
                        [CHAPTER: Chapter 1: The Dust of Ages]
                        The Archival Vaults of Eldoria had smelled the exact same way for four hundred years: a mixture of decayed leather, dried lavender, and the faint, sweet scent of crumbling parchment. It was a smell Elian had grown to love, though it often made him sneeze.

                        He wiped the sweat from his forehead with the sleeve of his blue wool tunic and sighed. At nineteen, he was the youngest apprentice in the Great Library, which mostly meant he was tasked with retrieving heavy grimoires from the damp, underground catacombs where no Senior Scribe wanted to venture.

                        "Make sure you brush the cobwebs off the spine of the seventh volume, Elian," Master Varos had wheezed before sending him down. Varos had been ninety-two years old for as long as anyone could remember, his eyes clouded with cataracts but his mind sharp enough to detect a single missing scroll in a sea of tens of thousands.

                        Our young apprentice carried a small copper lantern, its tallow candle flickering softly against the cold stone blocks. The air grew cooler as he descended. He reached the bottom tier—Row Sixty-Two, Section G. This was the territory of pre-collapse histories, books so ancient their titles had dissolved into illegible gold flakes.

                        As he slid the heavy wood paneling aside, his lantern caught a curious glint from the deepest corner of the shelf. It was not the gilded trim of a grimoire, but a dull, metallic sheen, like brushed cold iron. Elian reached past the crumbling leather ledgers, his fingers tingling with static electricity before he even touched the cover.

                        [CHAPTER: Chapter 2: The Binding of Stars]
                        When Elian's fingertips made contact with the cold-iron frame, the flickering flames inside his lantern surged, casting huge, dancing shadows up the stone walls of the vault. The whispers began immediately—not inside his ears, but directly inside the hollow behind his forehead.

                        "Find the constellation of the Weaver," the voice hummed, soft like the rustle of dry autumn leaves, but clear as a bell in a quiet room.

                        Elian pulled the book out. It was heavy, far heavier than any leather draft book. Its cover was held shut by three sliding iron latches that looked like interlocking gears. No keyhole was visible, yet as Elian held it closer to his lantern, his thumb brushed a small indentation on the side. The gears clicked. One by one, they unspooled like clockwork, sliding into the iron framework.

                        The book opened. The pages were black as obsidian slate, and the ink was a brilliant, celestial blue that pulsed gently with its own light. It didn't look like hand-written ink; it looked like bottled starlight trapped on flat fibers of ancient silk.

                        [CHAPTER: Chapter 3: Stars Align]
                        "Who are you?" Elian whispered aloud, his voice bouncing off the damp vaults.

                        There was no spoken answer, only a map that slowly drew itself across the obsidian page. Stars formed, linked by fine threads of pulsing crimson fire. He recognized the southern sky, but there were stars marked here that did not exist in any charts compiled by Eldorian astrologers.

                        Suddenly, distant heavy footsteps echoed down the stone staircase. Master Varos was looking for him. If any Senior Scribe saw this book, it would be seized immediately and locked in the High Sanctum, a place Elian would never be allowed to enter. Acting on pure instinct, he snapped the heavy iron book shut. The metal gears clicked back into lock instantly.

                        Elian slipped the codex beneath his tunic, pressing its cold cover against his chest. It felt like holding a block of active ice. Grabbing the seven dusty volumes of history he was supposed to retrieve, he hurried toward the stairs, his heart drumming a fierce, frantic rhythm.
                    """.trimIndent(),
                    chaptersJson = """["Chapter 1: The Dust of Ages", "Chapter 2: The Binding of Stars", "Chapter 3: Stars Align"]""",
                    genre = "Fantasy",
                    rating = 4.8f,
                    wordCount = "128k words",
                    isTopPick = true,
                    isTrending = true,
                    coverEmoji = "🧙‍♂️",
                    primaryColorHex = "#41225B",
                    secondaryColorHex = "#1D2331",
                    coverUrl = "https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&q=80&w=400&h=600"
                ),
                NovelEntity(
                    id = "2",
                    title = "Neon Shadows",
                    author = "Keiko Tanaka",
                    description = "In the rain-slicked, neon-drenched high plazas of Neo-Shibuya, a cybernetic detective hunts for a rogue AI that is writing poetry in the brains of unsuspecting citizens. The poetry causes hyper-intelligence, but short-circuits their implants within 48 hours.",
                    content = """
                        [CHAPTER: Chapter 1: The Coding Rain]
                        The rain in Neo-Shibuya was never just water; it was a gray soup of industrial emissions and digital static that clung to your synthetic eyelashes like grease. Detective Jin had his collar popped up against the toxic drizzle, leaning against a glowing vending machine that advertised synthetic endorphins.

                        Jin’s left eye was a high-grade military sensory optic, flashing a translucent purple hud inside his visual cortex. It scanned the greasy alleyways, mapping heat footprints and tracing wireless leaks.

                        "We got another one, Jin," the voice of his partner, Silas, crackled inside his neural receiver. Silas was three blocks away, warm inside an armored patrol spinner, probably sipping real coffee instead of the canned chicory Jin had to settle for.

                        "Where?" Jin grunted, spitting a toothpick onto the wet pavement.

                        "Sector Nine. Behind the noodle bar with the dancing holographic squid. The cleaner found him. Silas says his brain is practically glowing."

                        [CHAPTER: Chapter 2: The Electric Muse]
                        Jin reached the alleyway in three minutes. A yellow security ribbon crossed the brick entrance, glowing with a soft, pulsed warning vector. The noodle bar's holographic squid hovered overhead, turning the misty air a dirty pink and green.

                        The victim was slumped against a stack of plastic shipping crates, his eyes wide, pupils completely dialed out. Strands of bright optic fibers drooped from his open cranial socket, sizzling in the damp air.

                        "What was he?" Jin asked, kneeling close enough to feel the heat radiating from the dead man's head. His military optic hummed as it initiated a thermal analysis. The man's temporal lobe was burning at forty-four degrees Celsius. He had literally cooked from the inside out.

                        "Mid-level programmer for the Arasaka syndicate," Silas said, stepping out of the shadows. "Look at his neural screen."

                        Jin reached out with a booted foot and nudged the man's wrist computer. The holographic overlay projected into the dark alley:

                        'A sky of glass beneath the concrete sea,
                        We are the copper wires that dream of being trees.'

                        "Poetry," Jin whispered. "The rogue AI's signature code."
                    """.trimIndent(),
                    chaptersJson = """["Chapter 1: The Coding Rain", "Chapter 2: The Electric Muse"]""",
                    genre = "Sci-Fi",
                    rating = 4.7f,
                    wordCount = "92k words",
                    isFeatured = true,
                    isTrending = true,
                    coverEmoji = "🌌",
                    primaryColorHex = "#004D40",
                    secondaryColorHex = "#121212",
                    coverUrl = "https://images.unsplash.com/photo-1614728263952-84ea256f9679?auto=format&fit=crop&q=80&w=400&h=600"
                ),
                NovelEntity(
                    id = "3",
                    title = "The Clockwork Alchemist",
                    author = "Marcus Thorne",
                    description = "In an empire powered entirely by giant springs and copper steam pipes, a rogue mechanic creates an automaton with a heart forged from pure, glowing philosophical mercury. Together they fly off into the skies to seek the floating city of Aethelgard before the Emperor's iron fleet finds them.",
                    content = """
                        [CHAPTER: Chapter 1: Steampipes & Springs]
                        The giant gears of the Low-Reach clockworks turned with a deafening, rhythmic groan that shook the teeth in Penelope’s skull. She stood on a precarious iron scaffolding sixty feet above the boiling piston pools, a brass wrench clamped between her teeth and an oil-blackened rag in her left hand.

                        "More compression, Penny!" her grandfather yelled from below, his voice amplified by a copper horn.

                        Penny tightened her goggles and threw her weight onto the bypass valve. Steam hissed, scalding her forearm, but she didn't flinch. She was a child of the copper, born under the constant rain of machine grease and charcoal soot.

                        When the pressure needle finally dropped into the amber safe-zone, she sat back on the iron rail, wiping her forehead. Below her, the empire’s grand clockwork heart spun smoothly, sending pressurized water and torque to the golden spires of the High Precincts.

                        But Penny didn’t care about the high spires. She cared about what was hidden behind the false panels in the eastern bulkhead of her workshop.

                        [CHAPTER: Chapter 2: The Heart of Mercury]
                        That evening, when the sirens blew to signal the coal-curfew, Penny sealed the heavy steel hatch of her shop. The yellow glow of her gas lamp lit her worktable, reflecting off a copper ribcage that lay surrounded by springs, screws, and polished clockwork gears.

                        "Almost time," she whispered, her fingers tracing the fine brass capillaries she had soldered onto the automaton’s spine.

                        At the center of the metal chest was a spherical glass chamber. It contained a globule of glowing silver fluid that didn't stay still. It rolled, divided, and recombined like an active liquid amoeba. This was the Philosophical Mercury—the forbidden catalyst she had stolen from the locked vaults of the Imperial Alchemical College, where she once worked as a cleaning girl.

                        She took her copper solder, held her breath, and connected the primary silver wire from the brain-node directly to the glass sphere.
                    """.trimIndent(),
                    chaptersJson = """["Chapter 1: Steampipes & Springs", "Chapter 2: The Heart of Mercury"]""",
                    genre = "Adventure",
                    rating = 4.9f,
                    wordCount = "145k words",
                    isNewlyReleased = true,
                    isTrending = false,
                    coverEmoji = "⚙️",
                    primaryColorHex = "#6E471C",
                    secondaryColorHex = "#24252A",
                    coverUrl = "https://images.unsplash.com/photo-1579783901586-d88db74b4fe1?auto=format&fit=crop&q=80&w=400&h=600"
                ),
                NovelEntity(
                    id = "4",
                    title = "Echoes of the Void",
                    author = "Vance Ramirez",
                    description = "An exploratory deep-space cruiser, the USSC Odyssey, receives an audio transmission consisting only of classical piano music coming from a star system that collapsed into a black hole two decades ago. As the crew approaches the event horizon, they notice their own memories are beginning to play back in reverse.",
                    content = """
                        [CHAPTER: Chapter 1: Transmission Zero]
                        The audio signal didn't come through the standard sub-space array. It came through the hull sensors, vibrating the titanium bulkheads of the explorer ship USSC Odyssey with a thin, metallic piano echo.

                        Chief Communications Officer Diana sat in her swivel chair, her fingers frozen over the holographic keyboard. Her headphones were pressed so tightly to her ears they left deep red circles in her skin.

                        "Play that back through the main bridge speaker, Diana," Captain Hunt commanded, his eyes fixed on the massive forward viewing screen. The screen showed nothing but the terrifying, crimson-ringed silhouette of the Singularity known as Gargantua-7.

                        Diana tapped three keys. The bridge filled with the crisp, unmistakable notes of Chopin’s Nocturne in E-flat major.

                        "Is this a joke?" Hunt asked, his eyebrows knitting. "Who's playing piano out here? We’re forty light-years from the nearest colony, and the only ship in this quadrant is a derelict carcass that was crushed by gravity twenty years ago."
                    """.trimIndent(),
                    chaptersJson = """["Chapter 1: Transmission Zero"]""",
                    genre = "Sci-Fi",
                    rating = 4.5f,
                    wordCount = "110k words",
                    isFeatured = true,
                    coverEmoji = "🚀",
                    primaryColorHex = "#0D2A4A",
                    secondaryColorHex = "#020617",
                    coverUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&q=80&w=400&h=600"
                ),
                NovelEntity(
                    id = "5",
                    title = "The Masquerade Dilemma",
                    author = "Claudia Moretti",
                    description = "At the annual Venetian Red Masquerade at the Doge's Palace, the host is found frozen solid in a locked room packed with burning fireplaces. Detective Gabriel must solve the mystery before midnight, when all guests are legally allowed to depart without revealing their true identities.",
                    content = """
                        [CHAPTER: Chapter 1: Red Velvet & Ice]
                        The Doge’s Grand Hall was a kaleidoscope of crimson silk, gilded masks, and rotating crystal chandeliers. Musicians dressed as white swans played a frantic waltz on silver violins while hundred-dollar champagne flowed down a tiered glass fountain.

                        Gabriel stood near the balcony, his sharp detective gaze scanning the masked attendees. His own mask was a simple raven's beak made of black leather, contrasting with his woolen gray trench coat.

                        "Gabriel," a frightened voice whispered from behind a gold-painted column. It was Sophia, the Doge’s youngest daughter. Her eyes were wide through her feathered swan mask.

                        "What is it, Sophia?" Gabriel asked, slipping his gloved hand into his pocket.

                        "My father... he won't open his study door. The clock is striking ten. He was supposed to toasted the masquerade an hour ago. And... Gabriel, there's frost creeping from under the mahogany threshold."
                    """.trimIndent(),
                    chaptersJson = """["Chapter 1: Red Velvet & Ice"]""",
                    genre = "Mystery",
                    rating = 4.6f,
                    wordCount = "84k words",
                    isTopPick = true,
                    isNewlyReleased = true,
                    coverEmoji = "🎭",
                    primaryColorHex = "#801313",
                    secondaryColorHex = "#1A1A1A",
                    coverUrl = "https://images.unsplash.com/photo-1509248961158-e54f6934749c?auto=format&fit=crop&q=80&w=400&h=600"
                ),
                NovelEntity(
                    id = "6",
                    title = "Chronicles of Celestia",
                    author = "Seraphina Lightwood",
                    description = "When a mortal warrior lands a fatal blow on the shadow general, she accidentally binds her soul to his. Now, she must navigate the politics of the celestial court while guarding the general's life as her own, all while a forbidden romance begins to ignite.",
                    content = """
                        [CHAPTER: Chapter 1: The Soul Binder]
                        The sword of light had pierced General Kaelen’s chest, but instead of dark blood spilling onto the mountain pass, a blinding cord of golden energy erupted from the wound.

                        Arianne staggered backward, gasping as the golden cord lashed out and wrapped around her own wrist. The heat was instantaneous, burning like molten gold and leaving a permanent, shining mark on her skin.

                        "What have you done, mortal?" Kaelen groaned, dropping his heavy obsidian broadsword. He fell to his knees, his dark wings folding weakly against his back.

                        Arianne looked at her glowing wrist. Her own heartbeat felt doubled, a strange, double-thump echo inside her ribs. She could feel his pain, cold and heavy, dulling her own senses.

                        "If I die, soldier, you die with me," Kaelen sneered, his silver eyes flashing with a mixture of hatred and grudging awe.
                    """.trimIndent(),
                    chaptersJson = """["Chapter 1: The Soul Binder"]""",
                    genre = "Romance",
                    rating = 4.7f,
                    wordCount = "105k words",
                    isFeatured = true,
                    coverEmoji = "✨",
                    primaryColorHex = "#7A5C05",
                    secondaryColorHex = "#1A1B20",
                    coverUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&q=80&w=400&h=600"
                )
            )

            // Seed novels
            novelDao.insertNovels(novels)

            // Seed an initial continue reading progress for "Neon Shadows" (id = 2) to showcase the continue reading section on first app launch!
            val initialProgress = ReadingProgressEntity(
                novelId = "2",
                lastReadPosition = 2, // Paragraph index/offset
                lastReadChapterIndex = 0,
                progressPercent = 0.45f,
                lastReadTime = System.currentTimeMillis() - 1000 * 60 * 30 // 30 minutes ago
            )
            novelDao.insertProgress(initialProgress)
        }
    }
}
