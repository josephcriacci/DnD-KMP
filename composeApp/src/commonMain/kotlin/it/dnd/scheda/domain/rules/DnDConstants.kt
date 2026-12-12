package it.dnd.scheda.domain.rules

object DnDConstants {
    val HIT_DIE_SIZES = listOf(6, 8, 10, 12, 20)
    val HIT_DIE_LABELS = listOf("d6", "d8", "d10", "d12", "d20")
    val CASTER_TYPE_LABELS = listOf("Nessuno", "Incantatore Preparato", "Incantatore Innato")
    val PREPARED_CASTER_PROGRESSION_LABELS = listOf(
        "Full Caster (fino al 9° livello)",
        "Half Caster (fino al 5° livello)"
    )
    val CASTING_ABILITY_LABELS = listOf("Intelligenza", "Saggezza", "Carisma")
    val CASTING_ABILITY_KEYS = listOf("int", "sag", "car")

    val SPELL_LEVEL_LABELS = listOf(
        "Trucchetto", "1° livello", "2° livello", "3° livello", "4° livello",
        "5° livello", "6° livello", "7° livello", "8° livello", "9° livello"
    )

    val SPELL_SCHOOLS = listOf(
        "Abiurazione", "Ammaliamento", "Divinazione", "Evocazione",
        "Illusione", "Invocazione", "Necromanzia", "Trasmutazione"
    )

    val ABILITY_KEYS = listOf("for", "des", "cos", "int", "sag", "car")
    val ABILITY_NAMES = listOf(
        "Forza", "Destrezza", "Costituzione", "Intelligenza", "Saggezza", "Carisma"
    )

    val SKILL_NAMES = listOf(
        "Acrobazia", "Addestrare Animali", "Arcano", "Atletica", "Furtività",
        "Indagare", "Inganno", "Intimidire", "Intrattenere", "Intuizione",
        "Medicina", "Natura", "Percezione", "Persuasione", "Rapidità di mano",
        "Religione", "Sopravvivenza", "Storia"
    )

    val SKILL_ABILITIES = listOf(
        "des", "sag", "int", "for", "des", "int", "car", "car", "car", "sag",
        "sag", "int", "sag", "car", "des", "int", "sag", "int"
    )

    val DAMAGE_TYPES = listOf(
        "Contundente", "Tagliente", "Perforante", "Acido", "Freddo", "Fuoco",
        "Forza", "Fulmine", "Necrotico", "Veleno", "Psichico", "Radiante", "Tuono"
    )

    val WEAPON_CATEGORIES = listOf("Semplice", "Da guerra")
    val ARMOR_CATEGORIES = listOf("Leggera", "Media", "Pesante", "Speciale")
    val WEAPON_TYPES = listOf("Mischia", "Distanza")
    val DEX_CAP_LABELS = listOf("Nessun limite", "+0", "+1", "+2", "+3", "+4", "+5", "+6")
    val ARMOR_PROFICIENCY_CATEGORIES = listOf("Leggera", "Media", "Pesante", "Scudi")

    val ABILITY_RECHARGES = listOf("Riposo breve", "Riposo lungo", "Mai")
    val FEATURE_CATEGORIES = listOf("Capacità di Classe", "Tratto Razziale", "Misc")

    val FEATURE_USE_SCALING_LABELS = listOf(
        "Nessuno (solo valore fisso)",
        "+ Modificatore Forza",
        "+ Modificatore Destrezza",
        "+ Modificatore Costituzione",
        "+ Modificatore Intelligenza",
        "+ Modificatore Saggezza",
        "+ Modificatore Carisma",
        "+ Livello personaggio",
        "+ Metà livello personaggio (arrotondato per difetto)"
    )
    val FEATURE_USE_SCALING_KEYS = listOf(
        "none", "for", "des", "cos", "int", "sag", "car", "level", "half_level"
    )

    val COIN_KEYS = listOf("bronze", "silver", "electrum", "gold", "platinum")
    val COIN_NAMES = listOf("Bronzo", "Argento", "Electrum", "Oro", "Platino")
    val SPEED_KEYS = listOf("speed", "swimSpeed", "flySpeed")
    val SPEED_LABELS = listOf("VELOCITÀ · TERRA", "VELOCITÀ · ACQUA", "VELOCITÀ · VOLO")
    val CREATURE_SIZES = listOf("Minuscola", "Piccola", "Media", "Grande", "Enorme", "Mastodontica")

    val DEFAULT_NOTE_CATEGORIES = listOf(
        "Generale",
        "Missioni",
        "PNG",
        "Luoghi",
        "Storia & Lore",
        "Indizi & Oggetti"
    )
    val EQUIPMENT_TYPES = listOf("Arma", "Armatura", "Scudo", "Consumabile", "Altro")
}

data class ConditionInfo(
    val name: String,
    val effect: String
)

val DND_CONDITIONS = listOf(
    ConditionInfo(
        name = "Accecato",
        effect = "• Una creatura accecata non può vedere e fallisce automaticamente qualsiasi prova di caratteristica che richieda la vista.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio, mentre i tiri per colpire della creatura hanno svantaggio."
    ),
    ConditionInfo(
        name = "Affascinato",
        effect = "• Una creatura affascinata non può attaccare chi l'ha affascinata né bersagliarlo con capacità o effetti magici nocivi.\n" +
            "• Chi l'ha affascinata ha vantaggio a qualsiasi prova di caratteristica per interagire socialmente con la creatura."
    ),
    ConditionInfo(
        name = "Afferrato",
        effect = "• La velocità di una creatura afferrata diventa 0 e non può beneficiare di alcun bonus alla sua velocità.\n" +
            "• La condizione termina se chi afferra è incapacitato.\n" +
            "• La condizione termina inoltre se un effetto rimuove la creatura afferrata dalla portata di chi l'afferra o dall'effetto che la trattiene."
    ),
    ConditionInfo(
        name = "Assordato",
        effect = "• Una creatura assordata non può sentire e fallisce automaticamente qualsiasi prova di caratteristica che richieda l'udito."
    ),
    ConditionInfo(
        name = "Avvelenato",
        effect = "• Una creatura avvelenata ha svantaggio ai tiri per colpire e alle prove di caratteristica."
    ),
    ConditionInfo(
        name = "Incapacitato",
        effect = "• Una creatura incapacitata non può effettuare azioni né reazioni."
    ),
    ConditionInfo(
        name = "Indebolimento",
        effect = "L'indebolimento si misura in 6 livelli cumulativi (ogni livello applica anche gli effetti dei livelli precedenti):\n" +
            "• Livello 1: Svantaggio alle prove di caratteristica.\n" +
            "• Livello 2: Velocità dimezzata.\n" +
            "• Livello 3: Svantaggio ai tiri per colpire e ai tiri salvezza.\n" +
            "• Livello 4: Punti ferita massimi dimezzati.\n" +
            "• Livello 5: Velocità ridotta a 0.\n" +
            "• Livello 6: Morte.\n\n" +
            "Un riposo lungo riduce di 1 il livello di indebolimento, purché la creatura abbia mangiato e bevuto."
    ),
    ConditionInfo(
        name = "Invisibile",
        effect = "• Una creatura invisibile è impossibile da vedere senza l'ausilio della magia o di un senso speciale. Ai fini di nascondersi, la creatura è considerata pesantemente oscurata. La sua posizione può essere individuata da qualsiasi rumore che produce o dalle tracce che lascia.\n" +
            "• I tiri per colpire contro la creatura hanno svantaggio, mentre i tiri per colpire della creatura hanno vantaggio."
    ),
    ConditionInfo(
        name = "Paralizzato",
        effect = "• Una creatura paralizzata è incapacitata (non può effettuare azioni né reazioni) e non può muoversi né parlare.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio.\n" +
            "• Qualsiasi attacco che colpisce la creatura è un colpo critico se l'attaccante si trova entro 1,5 metri (5 piedi) dalla creatura."
    ),
    ConditionInfo(
        name = "Pietrificato",
        effect = "• Una creatura pietrificata viene trasformata, insieme a qualsiasi oggetto non magico che indossa o trasporta, in una sostanza solida inanimata (solitamente pietra). Il suo peso aumenta di dieci volte e cessa di invecchiare.\n" +
            "• La creatura è incapacitata, non può muoversi né parlare ed è inconsapevole di ciò che la circonda.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• La creatura ha resistenza a tutti i danni.\n" +
            "• La creatura è immune al veleno e alle malattie (veleni o malattie già presenti nel suo organismo vengono sospesi, non neutralizzati)."
    ),
    ConditionInfo(
        name = "Privo di sensi",
        effect = "• Una creatura priva di sensi è incapacitata, non può muoversi né parlare ed è inconsapevole di ciò che la circonda.\n" +
            "• La creatura lascia cadere tutto ciò che sta tenendo in mano e cade prona.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio.\n" +
            "• Qualsiasi attacco che colpisce la creatura è un colpo critico se l'attaccante si trova entro 1,5 metri (5 piedi) dalla creatura."
    ),
    ConditionInfo(
        name = "Prono",
        effect = "• L'unica opzione di movimento di una creatura prona è strisciare, a meno che non si alzi in piedi ponendo così fine alla condizione.\n" +
            "• La creatura ha svantaggio ai tiri per colpire.\n" +
            "• Un tiro per colpire contro la creatura ha vantaggio se l'attaccante si trova entro 1,5 metri (5 piedi) dalla creatura. Altrimenti, il tiro per colpire ha svantaggio."
    ),
    ConditionInfo(
        name = "Spaventato",
        effect = "• Una creatura spaventata ha svantaggio alle prove di caratteristica e ai tiri per colpire mentre la fonte della sua paura è nella sua linea di vista.\n" +
            "• La creatura non può avvicinarsi volontariamente alla fonte della sua paura."
    ),
    ConditionInfo(
        name = "Stordito",
        effect = "• Una creatura stordita è incapacitata (non può effettuare azioni né reazioni), non può muoversi e può parlare solo a fatica.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio."
    ),
    ConditionInfo(
        name = "Trattenuto",
        effect = "• La velocità di una creatura trattenuta diventa 0 e non può beneficiare di alcun bonus alla sua velocità.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio, mentre i tiri per colpire della creatura hanno svantaggio.\n" +
            "• La creatura ha svantaggio ai tiri salvezza su Destrezza."
    )
)
