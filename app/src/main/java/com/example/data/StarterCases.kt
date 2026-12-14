package com.example.data

import com.example.model.CasePack
import com.example.model.ClueQuestion
import com.example.model.DetectiveRank
import com.example.model.MysteryCase
import com.example.model.StoryChapter
import com.example.model.Suspect
import java.time.LocalDate
import java.time.temporal.WeekFields
import kotlin.math.abs

object StarterCases {

    val all: List<MysteryCase> = listOf(
        // 1. Crime Scene
        MysteryCase(
            id = "case_01_neon_alley",
            title = "Murder Under Neon Rain",
            pack = CasePack.CRIME_SCENE,
            story = "Jazz promoter Eddie Kane collapsed behind the Velvet Alley club just after midnight while rain washed the cobblestones. His brass pocket watch stopped at 12:14, shattered beside a spilled vial of bitter almond oil. Four regulars who owed him favors were still inside when the back door bolted shut.",
            suspects = listOf(
                Suspect("Clara Vance", "Torch Singer", "Claimed she was tuning her vocal mic upstairs.", "amber"),
                Suspect("Marco Bellini", "Club Chef", "Left flour footprints near the kitchen loading dock.", "crimson"),
                Suspect("Arthur Pendelton", "Bookie", "Seen pocketing an unsigned IOU near the bar.", "slate"),
                Suspect("Dr. Evelyn Shaw", "Chemist", "Knew Eddie from university pharmacy trials.", "emerald")
            ),
            questions = listOf(
                ClueQuestion(
                    prompt = "Which chemical compound famously smells like bitter almonds in classic forensic toxicology?",
                    options = listOf("Cyanide", "Chloroform", "Arsenic", "Mercury"),
                    correctIndex = 0,
                    revealedClue = "The vial contained potassium cyanide—eliminating Clara, who only handled stage props."
                ),
                ClueQuestion(
                    prompt = "Brass, like Eddie's shattered pocket watch, is primarily an alloy of copper and which metal?",
                    options = listOf("Tin", "Zinc", "Nickel", "Lead"),
                    correctIndex = 1,
                    revealedClue = "Trace zinc polish matched a ledger key, clearing Marco at the kitchen dock."
                ),
                ClueQuestion(
                    prompt = "Which planet in our solar system has the shortest day, rotating once in under 10 hours?",
                    options = listOf("Mars", "Mercury", "Jupiter", "Neptune"),
                    correctIndex = 2,
                    revealedClue = "Security logs confirm Arthur was settling bets at 12:14 when the watch shattered."
                ),
                ClueQuestion(
                    prompt = "What is the chemical symbol for potassium on the periodic table?",
                    options = listOf("Pt", "Po", "K", "P"),
                    correctIndex = 2,
                    revealedClue = "Lab-grade KCN labels from Dr. Shaw's university locker were found in the alley bin."
                ),
                ClueQuestion(
                    prompt = "Which gas makes up roughly 78% of Earth's atmosphere?",
                    options = listOf("Oxygen", "Nitrogen", "Carbon Dioxide", "Argon"),
                    correctIndex = 1,
                    revealedClue = "Nitrogen-sealed pharmacy ampoules match Dr. Evelyn Shaw's medical bag!"
                )
            ),
            culpritIndex = 3,
            difficulty = DetectiveRank.ROOKIE
        ),

        // 2. Crime Scene
        MysteryCase(
            id = "case_02_pier_thirteen",
            title = "The Pier 13 Payoff",
            pack = CasePack.CRIME_SCENE,
            story = "Harbor inspector Sam Cole vanished from Pier 13 at low tide, leaving only a salt-stained briefcase chained to a bollard. Inside was half a torn customs manifest and a receipt stamped in Lisbon. Four dockside witnesses swore they never heard the foghorn stop.",
            suspects = listOf(
                Suspect("Sal Morales", "Tugboat Captain", "Was refueling his vessel two slips away.", "slate"),
                Suspect("Greta Lindqvist", "Customs Clerk", "Stamped manifests before the evening shift.", "amber"),
                Suspect("Julian Cross", "Importer", "Had three crates impounded by Cole yesterday.", "crimson"),
                Suspect("Mina Patel", "Night Photographer", "Shooting long-exposure fog frames on the pier.", "emerald")
            ),
            questions = listOf(
                ClueQuestion(
                    prompt = "Lisbon is the capital city of which European nation?",
                    options = listOf("Spain", "Portugal", "Italy", "Greece"),
                    correctIndex = 1,
                    revealedClue = "Portuguese shipping stamps clear Sal Morales, whose tug never left harbor."
                ),
                ClueQuestion(
                    prompt = "What natural force primarily drives ocean tides on Earth?",
                    options = listOf("Ocean currents", "Gravitational pull of the Moon", "Deep sea vents", "Trade winds"),
                    correctIndex = 1,
                    revealedClue = "Low tide exposed Mina's tripod tracks undisturbed far from the bollard."
                ),
                ClueQuestion(
                    prompt = "Which instrument measures atmospheric pressure to forecast coastal storms?",
                    options = listOf("Anemometer", "Hygrometer", "Barometer", "Seismograph"),
                    correctIndex = 2,
                    revealedClue = "Greta logged the barometric drop inside the warm customs booth at 11 PM."
                ),
                ClueQuestion(
                    prompt = "What is the longest river in South America?",
                    options = listOf("Orinoco", "Parana", "Amazon", "Sao Francisco"),
                    correctIndex = 2,
                    revealedClue = "The impounded crates held smuggled Amazonian hardwood bound for Julian Cross."
                ),
                ClueQuestion(
                    prompt = "Sound travels fastest through which medium?",
                    options = listOf("Air", "Water", "Steel", "Vacuum"),
                    correctIndex = 2,
                    revealedClue = "Clanking steel chain marks match the bolt cutters hidden in Julian Cross's trunk!"
                )
            ),
            culpritIndex = 2,
            difficulty = DetectiveRank.ROOKIE
        ),

        // 3. Crime Scene
        MysteryCase(
            id = "case_03_midnight_press",
            title = "Deadlines at Midnight Press",
            pack = CasePack.CRIME_SCENE,
            story = "Investigative reporter Iris Blake was locked out of her newsroom while the morning edition's lead plates were stolen. Fresh cyan ink smudged the fire escape and a rotary phone hung off its hook. Four late-shift staffers were still on the third floor.",
            suspects = listOf(
                Suspect("Hank Mercer", "Typesetter", "Cleaning lead slugs by the linotype press.", "amber"),
                Suspect("Nadia Volkov", "Copy Editor", "Red-penning headlines near the reception desk.", "crimson"),
                Suspect("Devon Brooks", "Photo Lab Tech", "Developing silver-gelatin negatives in the darkroom.", "slate"),
                Suspect("Mayor's Aide Leo", "Press Liaison", "Waiting downstairs for an advance copy.", "emerald")
            ),
            questions = listOf(
                ClueQuestion(
                    prompt = "In CMYK printing, what does the letter 'K' stand for?",
                    options = listOf("Krypton", "Key (Black)", "Kernel", "Kerning"),
                    correctIndex = 1,
                    revealedClue = "Key black toner matched Devon's gloves—Wait, Devon had only developer stains, clearing him."
                ),
                ClueQuestion(
                    prompt = "Which German inventor pioneered the movable-type printing press in Europe around 1440?",
                    options = listOf("Johannes Gutenberg", "Martin Luther", "Albrecht Durer", "Carl Zeiss"),
                    correctIndex = 0,
                    revealedClue = "Hank's heavy lead linotype blocks never left the press room."
                ),
                ClueQuestion(
                    prompt = "In photography, which halogen element forms light-sensitive silver halide crystals on film?",
                    options = listOf("Neon", "Bromine", "Argon", "Helium"),
                    correctIndex = 1,
                    revealedClue = "Leo's visitor badge stayed logged at the ground-floor security turnstile."
                ),
                ClueQuestion(
                    prompt = "Which Shakespeare play features the line 'The lady doth protest too much, methinks'?",
                    options = listOf("Macbeth", "Othello", "Hamlet", "King Lear"),
                    correctIndex = 2,
                    revealedClue = "A folded copy of Hamlet hid Nadia Volkov's forged fire-escape keycard."
                ),
                ClueQuestion(
                    prompt = "What is the chemical symbol for lead?",
                    options = listOf("Ld", "Pb", "Le", "Pl"),
                    correctIndex = 1,
                    revealedClue = "Smudged cyan ink and stolen Pb plates were tucked inside Nadia's briefcase!"
                )
            ),
            culpritIndex = 1,
            difficulty = DetectiveRank.INSPECTOR
        ),

        // 4. Museum
        MysteryCase(
            id = "case_04_velvet_vitrine",
            title = "The Vanished Sun Scarab",
            pack = CasePack.MUSEUM,
            story = "During a blackout at the Obsidian Museum, a golden Egyptian scarab vanished from its laser-guarded glass vitrine. No glass broke, yet a faint smudge of beeswax lingered on the brass latch. Four VIP guests remained inside the Egyptology wing.",
            suspects = listOf(
                Suspect("Prof. Silas Ward", "Archaeologist", "Was cataloging cuneiform tablets in Wing B.", "amber"),
                Suspect("Vivienne Laurent", "Art Restorer", "Carried a satchel of conservation waxes.", "crimson"),
                Suspect("Gideon Park", "Security Chief", "Checking backup generators in the basement.", "slate"),
                Suspect("Countess Orlova", "Donor", "Admiring jewelry in the gift atrium.", "emerald")
            ),
            questions = listOf(
                ClueQuestion(
                    prompt = "Which ancient civilization built the Great Library of Alexandria?",
                    options = listOf("Ptolemaic Egypt", "Mesopotamia", "Carthage", "Phoenicia"),
                    correctIndex = 0,
                    revealedClue = "Generator logs verify Gideon Park was resetting basement breakers during the blackout."
                ),
                ClueQuestion(
                    prompt = "What is the hardest naturally occurring mineral on the Mohs scale?",
                    options = listOf("Quartz", "Topaz", "Corundum", "Diamond"),
                    correctIndex = 3,
                    revealedClue = "No diamond glass-cutter was used—clearing Countess Orlova, whose purse was searched."
                ),
                ClueQuestion(
                    prompt = "Which river flows northward through Egypt into the Mediterranean Sea?",
                    options = listOf("Tigris", "Euphrates", "Nile", "Jordan"),
                    correctIndex = 2,
                    revealedClue = "Prof. Ward's tablet notes were timestamped continuously in Wing B."
                ),
                ClueQuestion(
                    prompt = "Which famous stone inscribed in three scripts helped scholars decipher Egyptian hieroglyphs?",
                    options = listOf("Behistun Rock", "Rosetta Stone", "Hammurabi Stele", "Emerald Tablet"),
                    correctIndex = 1,
                    revealedClue = "Beeswax impressions on the brass latch match Vivienne's mold-making kit."
                ),
                ClueQuestion(
                    prompt = "What is the atomic symbol for Gold?",
                    options = listOf("Gd", "Ag", "Au", "Go"),
                    correctIndex = 2,
                    revealedClue = "A gilt-wax replica sat in place of the Au scarab inside Vivienne Laurent's satchel!"
                )
            ),
            culpritIndex = 1,
            difficulty = DetectiveRank.ROOKIE
        ),

        // 5. Museum
        MysteryCase(
            id = "case_05_starry_frame",
            title = "Frame Without a Canvas",
            pack = CasePack.MUSEUM,
            story = "At dawn, curators found a Renaissance portrait sliced cleanly out of its gilded frame in Gallery Four. A single brushstroke of ultramarine oil paint stained the marble plinth beneath. Four insiders held master keys to the climate-controlled vault.",
            suspects = listOf(
                Suspect("Lorenzo Conti", "Framer", "Repairs gilt moldings in the basement studio.", "amber"),
                Suspect("Helena Vance", "Curator", "Drafting loan papers for Vienna.", "crimson"),
                Suspect("Miles Chen", "Lighting Tech", "Calibrating UV gallery spotlights.", "slate"),
                Suspect("Alistair Grey", "Insurance Adjuster", "Inspecting humidity gauges overnight.", "emerald")
            ),
            questions = listOf(
                ClueQuestion(
                    prompt = "Traditionally, genuine ultramarine pigment was ground from which semi-precious stone?",
                    options = listOf("Malachite", "Lapis lazuli", "Amethyst", "Jade"),
                    correctIndex = 1,
                    revealedClue = "UV spotlight logs clear Miles Chen, who stayed on the catwalk all night."
                ),
                ClueQuestion(
                    prompt = "In which Italian city did the Renaissance famously begin in the 14th century?",
                    options = listOf("Venice", "Florence", "Naples", "Turin"),
                    correctIndex = 1,
                    revealedClue = "Lorenzo's framing knives were locked in the basement with zero oil residue."
                ),
                ClueQuestion(
                    prompt = "Which type of electromagnetic radiation sits just beyond violet light and can fade paintings?",
                    options = listOf("Infrared", "Ultraviolet", "Microwave", "Radio"),
                    correctIndex = 1,
                    revealedClue = "Helena Vance's Vienna courier manifest listed an extra rolled canvas tube."
                ),
                ClueQuestion(
                    prompt = "Who painted 'The School of Athens' and 'Sistine Madonna' during the High Renaissance?",
                    options = listOf("Donatello", "Raphael", "Botticelli", "Titian"),
                    correctIndex = 1,
                    revealedClue = "Alistair Grey's humidity logs confirm he remained in the East Wing."
                ),
                ClueQuestion(
                    prompt = "Which European capital city is home to the Belvedere and Kunsthistorisches museums?",
                    options = listOf("Prague", "Zurich", "Vienna", "Brussels"),
                    correctIndex = 2,
                    revealedClue = "The genuine oil portrait was rolled inside Helena Vance's Vienna diplomatic crate!"
                )
            ),
            culpritIndex = 1,
            difficulty = DetectiveRank.INSPECTOR
        ),

        // 6. Museum
        MysteryCase(
            id = "case_06_chronometer_heist",
            title = "Ticks of the Brass Astrolabe",
            pack = CasePack.MUSEUM,
            story = "A rare 17th-century brass astrolabe disappeared from the Maritime Hall while chimes struck three. A wet umbrella left a ring of rainwater beside the alarm panel, yet no wires were cut. Four horology experts attended the late-night symposium.",
            suspects = listOf(
                Suspect("Dr. Otto Kroll", "Horologist", "Lecturing on pendulum escapements.", "slate"),
                Suspect("Beatrice Thorne", "Archivist", "Carrying linen gloves and parchment maps.", "amber"),
                Suspect("Caleb Vance", "Marine Historian", "Arrived soaked from the midnight downpour.", "crimson"),
                Suspect("Sonia Takahashi", "Acoustics Engineer", "Testing bell resonance in the dome.", "emerald")
            ),
            questions = listOf(
                ClueQuestion(
                    prompt = "Mariners historically used an astrolabe or sextant to determine which coordinate?",
                    options = listOf("Latitude", "Depth", "Wind speed", "Salinity"),
                    correctIndex = 0,
                    revealedClue = "Dome resonance recordings prove Sonia never left the upper balcony."
                ),
                ClueQuestion(
                    prompt = "Who formulated the laws of pendulum motion after watching a swinging chandelier in Pisa?",
                    options = listOf("Isaac Newton", "Galileo Galilei", "Johannes Kepler", "Tycho Brahe"),
                    correctIndex = 1,
                    revealedClue = "Dr. Kroll was on stage answering pendulum questions at 3:00 AM."
                ),
                ClueQuestion(
                    prompt = "Which meridian passes through Greenwich, London, defining 0 degrees longitude?",
                    options = listOf("Tropic of Cancer", "Prime Meridian", "International Date Line", "Equator"),
                    correctIndex = 1,
                    revealedClue = "Beatrice's dry umbrella stayed checked at the front cloakroom."
                ),
                ClueQuestion(
                    prompt = "What unit measures electrical resistance in alarm circuits?",
                    options = listOf("Watt", "Volt", "Ohm", "Ampere"),
                    correctIndex = 2,
                    revealedClue = "A magnetic reed bypass—not cut wires—matched Caleb Vance's toolkit."
                ),
                ClueQuestion(
                    prompt = "Which metal is liquid at standard room temperature?",
                    options = listOf("Gallium", "Mercury", "Bismuth", "Sodium"),
                    correctIndex = 1,
                    revealedClue = "Caleb Vance tilted the mercury switch cleanly and hid the astrolabe in his rain slicker!"
                )
            ),
            culpritIndex = 2,
            difficulty = DetectiveRank.INSPECTOR
        ),

        // 7. Mansion
        MysteryCase(
            id = "case_07_blackwood_will",
            title = "Ashes in Blackwood Study",
            pack = CasePack.MANSION,
            story = "Thunder rattled Blackwood Manor when Lord Blackwood's revised will burned in the study hearth. Only charred parchment edges and a crystal decanter of spilled port remained on the mahogany desk. Four heirs waited in the adjoining conservatory.",
            suspects = listOf(
                Suspect("Julian Blackwood", "Eldest Nephew", "Pacing near the conservatory French doors.", "crimson"),
                Suspect("Camille Blackwood", "Niece", "Playing quiet Chopin nocturnes on the piano.", "amber"),
                Suspect("Winston Sterling", "Family Solicitor", "Kept the sealed backup deed in his briefcase.", "slate"),
                Suspect("Margaret Frost", "Housekeeper", "Bringing silver tea service from the pantry.", "emerald")
            ),
            questions = listOf(
                ClueQuestion(
                    prompt = "What gas is required in air for combustion to sustain fire inside a hearth?",
                    options = listOf("Helium", "Oxygen", "Nitrogen", "Neon"),
                    correctIndex = 1,
                    revealedClue = "Witnesses heard Camille's uninterrupted piano nocturne throughout the storm."
                ),
                ClueQuestion(
                    prompt = "Which Polish-French composer wrote famous piano Nocturnes during the Romantic era?",
                    options = listOf("Ludwig van Beethoven", "Frederic Chopin", "Antonio Vivaldi", "Johann Sebastian Bach"),
                    correctIndex = 1,
                    revealedClue = "Margaret Frost had two full hands carrying the heavy silver tea service."
                ),
                ClueQuestion(
                    prompt = "Port wine originally hails from the Douro Valley of which country?",
                    options = listOf("France", "Portugal", "Argentina", "Chile"),
                    correctIndex = 1,
                    revealedClue = "Winston Sterling's briefcase still held the intact notarized copy."
                ),
                ClueQuestion(
                    prompt = "Which element has atomic number 6 and forms the charcoal left by burned paper?",
                    options = listOf("Calcium", "Carbon", "Cobalt", "Chlorine"),
                    correctIndex = 1,
                    revealedClue = "Carbon soot smudged the French door latch leading to Julian's muddy boots."
                ),
                ClueQuestion(
                    prompt = "What is the speed of light in a vacuum, approximately?",
                    options = listOf("300,000 km/s", "30,000 km/s", "3,000 km/s", "150,000 km/s"),
                    correctIndex = 0,
                    revealedClue = "A lightning flash framed Julian Blackwood tossing the will into the embers!"
                )
            ),
            culpritIndex = 0,
            difficulty = DetectiveRank.INSPECTOR
        ),

        // 8. Mansion
        MysteryCase(
            id = "case_08_grandfather_clock",
            title = "The Thirteenth Chime",
            pack = CasePack.MANSION,
            story = "Someone tampered with Blackwood Manor's antique grandfather clock so its chimes masked a safe burglary upstairs. A silver cufflink lay wedged beneath the brass pendulum weight. Four weekend guests stayed on the second-floor landing.",
            suspects = listOf(
                Suspect("Dr. Victor Vance", "Physician", "Reading medical journals in the parlor.", "slate"),
                Suspect("Lady Astrid Holm", "Botanist", "Pressing nocturnal orchids in the greenhouse.", "emerald"),
                Suspect("Sebastian Reed", "Financier", "Wore tuxedo cuffs missing one silver clasp.", "crimson"),
                Suspect("Clara Lin", "Violinist", "Rehearsing muted scales in the east wing.", "amber")
            ),
            questions = listOf(
                ClueQuestion(
                    prompt = "A pendulum's swing period depends mainly on gravity and what property of the pendulum?",
                    options = listOf("Bob mass", "Rod length", "Brass color", "Air humidity"),
                    correctIndex = 1,
                    revealedClue = "Clara's violin practice was confirmed by two maids in the east wing."
                ),
                ClueQuestion(
                    prompt = "In botany, what pigment gives plant leaves their green color and absorbs sunlight?",
                    options = listOf("Melanin", "Chlorophyll", "Keratin", "Hemoglobin"),
                    correctIndex = 1,
                    revealedClue = "Greenhouse soil boots showed Lady Astrid never re-entered the main hall."
                ),
                ClueQuestion(
                    prompt = "What is the chemical symbol for Silver?",
                    options = listOf("Si", "Sr", "Ag", "Au"),
                    correctIndex = 2,
                    revealedClue = "Dr. Vance's tweed jacket had buttoned cuffs—no silver Ag cufflinks."
                ),
                ClueQuestion(
                    prompt = "Which Greek god of time is the root of the word 'chronology'?",
                    options = listOf("Apollo", "Chronos", "Hermes", "Ares"),
                    correctIndex = 1,
                    revealedClue = "The tampered clock gears bore scratch marks from a steel money clip."
                ),
                ClueQuestion(
                    prompt = "How many degrees are in a full circle of a clock face?",
                    options = listOf("180", "270", "360", "720"),
                    correctIndex = 2,
                    revealedClue = "Sebastian Reed's missing silver cufflink proves he rigged the 13th chime!"
                )
            ),
            culpritIndex = 2,
            difficulty = DetectiveRank.CHIEF_INSPECTOR
        ),

        // 9. Train
        MysteryCase(
            id = "case_09_midnight_car_four",
            title = "Sleeper Car Four",
            pack = CasePack.TRAIN,
            story = "Somewhere across the Alpine pass, a diplomatic pouch vanished from Sleeper Car Four of the Noir Express. Only snow fell outside the locked vestibule, yet a faint scent of Turkish coffee lingered near the berth. Four passengers held sleeper tickets in Car Four.",
            suspects = listOf(
                Suspect("Henri Moreau", "Diplomat", "Was sipping espresso in the dining car.", "amber"),
                Suspect("Svetlana Kirov", "Chess Master", "Studying openings in Berth 4B.", "slate"),
                Suspect("Marco Rossi", "Conductor", "Punching tickets two carriages back.", "emerald"),
                Suspect("Thomas Sterling", "Journalist", "Typed notes beside a warm brass thermos.", "crimson")
            ),
            questions = listOf(
                ClueQuestion(
                    prompt = "Which mountain range separates Italy from Switzerland and Austria?",
                    options = listOf("Pyrenees", "Alps", "Carpathians", "Urals"),
                    correctIndex = 1,
                    revealedClue = "Ticket stubs prove Conductor Rossi stayed in Car Two across the Alpine pass."
                ),
                ClueQuestion(
                    prompt = "In chess, which piece can move only diagonally across squares of one color?",
                    options = listOf("Rook", "Knight", "Bishop", "Queen"),
                    correctIndex = 2,
                    revealedClue = "Dining car waiters confirm Henri Moreau never left his corner booth."
                ),
                ClueQuestion(
                    prompt = "At standard atmospheric pressure, at what temperature Celsius does pure water boil?",
                    options = listOf("90°C", "100°C", "110°C", "120°C"),
                    correctIndex = 1,
                    revealedClue = "Svetlana Kirov's berth lock was jammed from the outside—clearing her."
                ),
                ClueQuestion(
                    prompt = "Which city straddles two continents across the Bosphorus Strait?",
                    options = listOf("Athens", "Istanbul", "Cairo", "Baku"),
                    correctIndex = 1,
                    revealedClue = "Istanbul-roasted Turkish coffee grounds stained Thomas Sterling's sleeve."
                ),
                ClueQuestion(
                    prompt = "What force causes a moving train to keep sliding forward when brakes lock on icy rails?",
                    options = listOf("Inertia", "Magnetism", "Buoyancy", "Osmosis"),
                    correctIndex = 0,
                    revealedClue = "A spilled thermos inside Berth 4A revealed Thomas Sterling hid the pouch!"
                )
            ),
            culpritIndex = 3,
            difficulty = DetectiveRank.INSPECTOR
        ),

        // 10. Train
        MysteryCase(
            id = "case_10_emerald_caboose",
            title = "Signal at Red Bridge",
            pack = CasePack.TRAIN,
            story = "The Noir Express screeched to a halt before Red Bridge when an emerald necklace disappeared from the dining car safe. A crimson velvet glove lay snagged on the emergency brake lever. Four passengers had slipped out during the tunnel blackout.",
            suspects = listOf(
                Suspect("Baroness Von Stein", "Heiress", "Claimed her diamond brooch was also missing.", "crimson"),
                Suspect("Dr. Miles Reed", "Geologist", "Carrying mineral samples from Prague.", "slate"),
                Suspect("Chef Marcel", "Pastry Chef", "Guarding souffles inside the galley kitchen.", "amber"),
                Suspect("Agent Eva Novak", "Courier", "Guarding a handcuffed briefcase in Car One.", "emerald")
            ),
            questions = listOf(
                ClueQuestion(
                    prompt = "Emerald is a green gemstone variety of which mineral?",
                    options = listOf("Beryl", "Feldspar", "Calcite", "Olivine"),
                    correctIndex = 0,
                    revealedClue = "Dr. Reed's locked sample case held only quartz and granite, clearing him."
                ),
                ClueQuestion(
                    prompt = "Prague is the capital of which Central European country?",
                    options = listOf("Slovakia", "Hungary", "Czechia", "Poland"),
                    correctIndex = 2,
                    revealedClue = "Chef Marcel's kitchen crew attested he never left the ovens."
                ),
                ClueQuestion(
                    prompt = "Which primary pigment or light color sits opposite green on a standard RGB/painter color wheel?",
                    options = listOf("Yellow", "Blue", "Red", "Cyan"),
                    correctIndex = 2,
                    revealedClue = "Agent Novak's briefcase seal remained unbroken under conductor watch."
                ),
                ClueQuestion(
                    prompt = "What element's crystal lattice gives diamond its extreme hardness?",
                    options = listOf("Silicon", "Carbon", "Boron", "Titanium"),
                    correctIndex = 1,
                    revealedClue = "The Baroness's 'stolen' brooch was actually safely pinned inside her cape!"
                ),
                ClueQuestion(
                    prompt = "Who wrote the classic railway mystery 'Murder on the Orient Express'?",
                    options = listOf("Arthur Conan Doyle", "Agatha Christie", "Raymond Chandler", "Dashiell Hammett"),
                    correctIndex = 1,
                    revealedClue = "Baroness Von Stein pulled the brake and staged the heist in crimson velvet gloves!"
                )
            ),
            culpritIndex = 0,
            difficulty = DetectiveRank.CHIEF_INSPECTOR
        )
    )

    fun getDailyCase(allCases: List<MysteryCase>, today: LocalDate = LocalDate.now()): MysteryCase {
        if (allCases.isEmpty()) return all.first()
        val idx = abs(today.toEpochDay().toInt()) % allCases.size
        return allCases[idx]
    }

    fun getCaseOfTheWeek(allCases: List<MysteryCase>, today: LocalDate = LocalDate.now()): MysteryCase {
        if (allCases.isEmpty()) return all.last()
        val wf = WeekFields.ISO
        val weekSeed = today.get(wf.weekBasedYear()) * 100 + today.get(wf.weekOfWeekBasedYear())
        val idx = (abs(weekSeed) + 3) % allCases.size
        return allCases[idx]
    }

    val tutorialCase: MysteryCase = MysteryCase(
        id = "tutorial_guided_case",
        title = "The Locked Locker Letter",
        pack = CasePack.CRIME_SCENE,
        story = "Welcome, Detective! A confidential ledger went missing from Precinct Locker 7 during shift change. Answer 3 quick evidence questions to clear innocent suspects, then accuse the true culprit!",
        suspects = listOf(
            Suspect("Officer Miles", "Desk Sergeant", "Stayed by the precinct switchboard all evening.", "slate"),
            Suspect("Clara Finch", "Night Typist", "Delivered coffee mugs to the second floor.", "amber"),
            Suspect("Victor Stone", "Evidence Runner", "Carried an empty brass key ring past Locker 7.", "crimson"),
            Suspect("Dr. Nora Reyes", "Lab Analyst", "Busy testing ink samples in the basement.", "emerald")
        ),
        questions = listOf(
            ClueQuestion(
                prompt = "Tip 1 — Forensics: Which metallic element is liquid at room temperature?",
                options = listOf("Mercury", "Iron", "Copper", "Gold"),
                correctIndex = 0,
                revealedClue = "Switchboard logs confirm Officer Miles never left his post."
            ),
            ClueQuestion(
                prompt = "Tip 2 — Observation: How many minutes are in one hour?",
                options = listOf("30", "45", "60", "90"),
                correctIndex = 2,
                revealedClue = "Dr. Reyes's basement swipe badge clears her—and Clara Finch stayed on Floor 2."
            ),
            ClueQuestion(
                prompt = "Tip 3 — Deduction: What city is the capital of France?",
                options = listOf("London", "Paris", "Berlin", "Rome"),
                correctIndex = 1,
                revealedClue = "Locker 7's brass wax smudge matches Victor Stone's evidence cart!"
            )
        ),
        culpritIndex = 2,
        difficulty = DetectiveRank.ROOKIE
    )

    val storyChapters: List<StoryChapter> = listOf(
        StoryChapter(
            id = "story_ch_1",
            chapterNumber = 1,
            title = "Chapter 1: Whispers in Fog Alley",
            synopsis = "A brass gear stamped with a crimson owl turns up beside a robbed courier near the docks.",
            rewardCoins = 80,
            rewardDiamonds = 5,
            mysteryCase = MysteryCase(
                id = "story_case_01",
                title = "Whispers in Fog Alley",
                pack = CasePack.CRIME_SCENE,
                story = "A courier carrying blueprints for the city clocktower collapsed in Fog Alley. Beside his satchel lay an engraved brass gear bearing a crimson owl crest—the mark of the Clockwork Syndicate.",
                suspects = listOf(
                    Suspect("Dante Moreau", "Locksmith", "Sharpening skeleton keys at his corner stall.", "crimson"),
                    Suspect("Lydia Vance", "Newspaper Vendor", "Stacking midnight editions on 4th Street.", "amber"),
                    Suspect("Capt. Briggs", "Harbor Patrol", "Inspecting dock lanterns in the rain.", "slate"),
                    Suspect("Theo Park", "Telegraph Clerk", "Decoding late maritime wires.", "emerald")
                ),
                questions = all[0].questions,
                culpritIndex = 0,
                difficulty = DetectiveRank.ROOKIE
            )
        ),
        StoryChapter(
            id = "story_ch_2",
            chapterNumber = 2,
            title = "Chapter 2: The Stolen Escapement",
            synopsis = "Following Moreau's ledger leads you to a midnight heist inside the Obsidian Museum's horology vault.",
            rewardCoins = 100,
            rewardDiamonds = 8,
            mysteryCase = MysteryCase(
                id = "story_case_02",
                title = "The Stolen Escapement",
                pack = CasePack.MUSEUM,
                story = "With Dante Moreau arrested, his notebook pointed to the Obsidian Museum. Overnight, an antique diamond escapement vanished from its velvet pedestal without tripping the weight sensor.",
                suspects = listOf(
                    Suspect("Arthur Quinn", "Night Guard", "Patrolling Gallery Two with a flashlight.", "slate"),
                    Suspect("Bianca Thorne", "Clock Restorer", "Oiling pendulum springs in the annex.", "crimson"),
                    Suspect("Prof. Hale", "Historian", "Reading manuscripts in the archive room.", "amber"),
                    Suspect("Maya Lin", "Curator", "Locking glass cases before closing.", "emerald")
                ),
                questions = all[5].questions,
                culpritIndex = 1,
                difficulty = DetectiveRank.CONSTABLE
            )
        ),
        StoryChapter(
            id = "story_ch_3",
            chapterNumber = 3,
            title = "Chapter 3: Shadows of Blackwood Manor",
            synopsis = "The Syndicate's financier hosts a secret auction behind locked doors during a midnight thunderstorm.",
            rewardCoins = 120,
            rewardDiamonds = 10,
            mysteryCase = MysteryCase(
                id = "story_case_03",
                title = "Shadows of Blackwood Manor",
                pack = CasePack.MANSION,
                story = "Bianca's confession revealed a buyer hiding at Blackwood Manor. During a lightning blackout, the syndicate's coded cipher ring disappeared from the library safe.",
                suspects = listOf(
                    Suspect("Lord Sterling", "Financier", "Checking wine cellars during the storm.", "slate"),
                    Suspect("Camille Frost", "Art Broker", "Standing near the library French doors.", "amber"),
                    Suspect("Victor Kane", "Auctioneer", "Carried a velvet-lined wooden box.", "crimson"),
                    Suspect("Dr. Elise Ward", "Archivist", "Translating Latin deeds in the parlor.", "emerald")
                ),
                questions = all[6].questions,
                culpritIndex = 2,
                difficulty = DetectiveRank.DETECTIVE
            )
        ),
        StoryChapter(
            id = "story_ch_4",
            chapterNumber = 4,
            title = "Chapter 4: Midnight on the Noir Express",
            synopsis = "The Syndicate leader boards the overnight train with the final cipher cylinder.",
            rewardCoins = 150,
            rewardDiamonds = 12,
            mysteryCase = MysteryCase(
                id = "story_case_04",
                title = "Midnight on the Noir Express",
                pack = CasePack.TRAIN,
                story = "Cornered by your investigation, the Syndicate courier boarded Sleeper Car Two of the Noir Express. Somewhere over the border bridge, the cipher cylinder switched compartments.",
                suspects = listOf(
                    Suspect("Henri Laurent", "Conductor", "Checking tickets in the dining lounge.", "slate"),
                    Suspect("Sonia Volkov", "Diplomat", "Guarding sealed letters in Berth 2A.", "amber"),
                    Suspect("Gideon Pike", "Clockmaker", "Traveling with brass calipers in Berth 2C.", "crimson"),
                    Suspect("Nurse Clara", "Passenger", "Brewing chamomile tea in the galley.", "emerald")
                ),
                questions = all[8].questions,
                culpritIndex = 2,
                difficulty = DetectiveRank.INSPECTOR
            )
        ),
        StoryChapter(
            id = "story_ch_5",
            chapterNumber = 5,
            title = "Chapter 5: The Grand Belltower Confrontation",
            synopsis = "Unmask the Owl Mastermind atop the city clocktower before midnight strikes.",
            rewardCoins = 220,
            rewardDiamonds = 20,
            mysteryCase = MysteryCase(
                id = "story_case_05",
                title = "The Grand Belltower",
                pack = CasePack.CRIME_SCENE,
                story = "All leads converge at the city belltower five minutes before midnight. Only the true Owl Mastermind knows how to unlock the city treasury vault under the chimes.",
                suspects = listOf(
                    Suspect("Commissioner Graves", "Deputy Chief", "Arrived with backup units on the stairs.", "slate"),
                    Suspect("Evelyn Sterling", "Councilwoman", "Drafting emergency warrants below.", "amber"),
                    Suspect("Julian Drake", "Tower Architect", "Holding the original brass master blueprints.", "crimson"),
                    Suspect("Serg. Miller", "Precinct Liaison", "Securing the street perimeter.", "emerald")
                ),
                questions = all[7].questions,
                culpritIndex = 2,
                difficulty = DetectiveRank.CHIEF_INSPECTOR
            )
        )
    )
}
