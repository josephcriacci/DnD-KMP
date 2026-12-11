# Adventure — 5e Character Sheet (`DnD-KMP`)

Applicazione multipiattaforma per la gestione delle schede personaggio di **Dungeons & Dragons 5ª Edizione (2014)**, sviluppata con **Kotlin Multiplatform** e **Compose Multiplatform** per **Android** e **Desktop (JVM)**.

L'app è interamente in italiano, funziona completamente offline salvando i dati in locale e offre un'interfaccia scura responsiva che si adatta automaticamente a smartphone, tablet e schermi desktop.

---

## Funzionalità principali

### Gestione Personaggi & Portabilità

- **Roster multi-personaggio**: crea, modifica ed elimina più schede salvate localmente sul dispositivo, ciascuna con ritratto personalizzabile.
- **Importazione ed esportazione JSON**: salva e condividi singole schede in formato `.json` (incluso il ritratto codificato in Base64), con migrazione automatica da versioni precedenti dello schema.
- **Esportazione PDF**: compila ed esporta automaticamente la scheda personaggio sul modello ufficiale 5e (`5E_CharacterSheet_Fillable.pdf`).
- **Unità di misura configurabili**: scegli dalle **Opzioni** tra **Piedi (`ft`)**, **Metri (`m`)** o **Celle** per velocità, portate e gittate (memorizzazione interna in celle: `1 cella = 5 ft = 1,5 m`, con visualizzazione affiancata delle celle accanto alla velocità) e tra **Libbre (`lb`)** o **Chilogrammi (`kg`)** per il peso dell'equipaggiamento (`1 kg = 2 lb`).

### Scheda Personaggio (6 sezioni)

1. **Personaggio**
   - Gestione **multiclasse** con Dadi Vita per classe e taglia (`d6`, `d8`, `d10`, `d12`, `d20`) e calcolo automatico del livello totale.
   - Statistiche di combattimento interattive: **Punti Ferita** (attuali, massimi, PF temporanei, gestione danni/cure), **Classe Armatura** (calcolata automaticamente da armature/scudi equipaggiati con supporto a modificatori temporanei), **Iniziativa**, **Velocità** (terra, acqua/nuoto, volo), **Percezione Passiva**, **Condizioni attive**, **Bonus Competenza** e **Ispirazione**.
   - **Caratteristiche** (FOR, DES, COS, INT, SAG, CAR) con calcolo automatico dei modificatori, **Tiri Salvezza** e tutte le **18 Abilità** (nessuna, mezza competenza, competenza, maestria).
   - **Riposo Breve** (spesa dei Dadi Vita per taglia e ricarica capacità) e **Riposo Lungo** (ripristino di PF, slot incantesimo, capacità, riposi brevi e dadi vita).
2. **Equipaggiamento**
   - Organizzato in **Armi**, **Difesa** (armature e scudi), **Consumabili** e **Misc**, con calcolo automatico del peso totale (`lb`).
   - Armi con calcolo automatico del tiro per colpire e danno (incluse competenze, danni aggiuntivi, proprietà, portata/gittata e uso a due mani).
   - Armature e scudi equipaggiabili con aggiornamento automatico della CA e gestione del limite di Destrezza.
   - Consumabili con tracciamento di istanze e usi residui per istanza.
   - **Capacità di carico (Carrying Capacity)**: calcolo automatico secondo le regole 5e (`15 × FOR`, `2×` per spingere/trascinare/sollevare, moltiplicatori di taglia da *Minuscola* a *Mastodontica*) con barra di progresso, indicazione percentuale e avviso di sovraccarico.
   - **Monete** (Bronzo, Argento, Electrum, Oro, Platino) con pulsanti rapidi e finestra di transazione (spendi, guadagna, imposta).
3. **Capacità**
   - Suddivise in **Capacità di Classe**, **Tratti Razziali** e **Misc**.
   - Supporto a capacità passive, a usi illimitati o limitati con scalatura automatica (valore fisso, modificatore di caratteristica, livello o metà livello) e ricarica su riposo breve o lungo.
4. **Incantesimi**
   - Configurabile **per singola classe** (con supporto al multiclasse incantatore): scegli per ciascuna classe se è incantatore e la relativa caratteristica (INT, SAG, CAR), con calcolo automatico di **CD** e **Tiro per colpire**.
   - Selettore rapido tra classi incantatrici con liste incantesimi, limiti di trucchetti/preparati e statistiche dedicati per ogni classe.
   - Gestione degli **Slot Incantesimo** condivisi dal 1° al 9° livello.
   - **Grimorio** ordinato per livello (da Trucchetto al 9° livello) con scuola di magia, indicatori di concentrazione/rituale e stato preparato/conosciuto.
5. **Companion**
   - Schede complete per uno o più compagni (famigli, compagni animali, cavalcature, seguaci) con PF, CA, caratteristiche, tiri salvezza, abilità, condizioni, capacità, equipaggiamento e note.
6. **Note**
   - Note di campagna organizzate per categorie predefinite (*Generale*, *Missioni*, *PNG*, *Luoghi*, *Storia & Lore*, *Indizi & Oggetti*) e categorie personalizzate.

---

## Stack tecnologico

| Componente | Tecnologia / Versione |
| --- | --- |
| Linguaggio | Kotlin `2.0.21` (Kotlin Multiplatform) |
| UI | Compose Multiplatform `1.7.0` (Material 3) |
| Serializzazione | `kotlinx-serialization-json` `1.7.3` |
| Target Android | AGP `8.5.2`, `minSdk 24`, `compileSdk` / `targetSdk 34`, AndroidX Activity Compose `1.9.3` |
| Target Desktop | JVM `17`, `compose.desktop.currentOs` |
| Esportazione PDF | Apache PDFBox `2.0.31` (Desktop) · `pdfbox-android` `2.0.27.0` (Android) |
| Build system | Gradle `8.9` |

---

## Struttura del progetto

```text
DnD-KMP/
├── .github/workflows/
│   └── release.yaml                 # Pipeline CI/CD per APK Android e installer Windows (.exe)
├── composeApp/
│   ├── build.gradle.kts             # Configurazione KMP, Android e Compose Desktop
│   ├── icons/                       # Icone applicazione (PNG / ICO)
│   └── src/
│       ├── commonMain/
│       │   ├── composeResources/    # Risorse condivise Compose (app_icon.png)
│       │   └── kotlin/it/dnd/scheda/
│       │       ├── App.kt                          # Entry point Compose, tema e navigazione principale
│       │       ├── domain/
│       │       │   ├── model/                      # Modelli dati (CharacterModels, SpellModels, EquipmentModels, FeatureAndNoteModels, AppSettings)
│       │       │   └── rules/                      # Costanti e regole 5e (DnDConstants, CharacterRules, CompanionRules)
│       │       ├── data/
│       │       │   ├── serialization/              # Serializzazione JSON e migrazione legacy (SheetSerializer, SettingsSerializer)
│       │       │   └── pdf/                        # Mapping condiviso dei campi AcroForm (PdfSheetFieldMapper)
│       │       ├── platform/
│       │       │   └── PlatformBridge.kt           # Interfaccia expect/actual per storage, file picker e PDF
│       │       └── ui/
│       │           ├── theme/                      # Palette e disegni Canvas (AppColors, CustomCanvas)
│       │           ├── components/                 # Componenti riusabili (AppButtonsAndCards, AppInputs, AppDialogs, CombatDialogs, StatsSections)
│       │           ├── screens/                    # Schermate principali (CharacterListScreen, CharacterSheetScreen, OptionsScreen)
│       │           └── tabs/
│       │               ├── character/              # Tab Personaggio, combattimento, riposi e modifica profilo
│       │               ├── equipment/              # Tab Equipaggiamento, form oggetti, monete e capacità di carico
│       │               ├── features/               # Tab Capacità e form capacità
│       │               ├── spells/                 # Tab Incantesimi, selettore classi, slot, grimorio e dialoghi
│       │               ├── companion/              # Tab Companion, combattimento, capacità ed equipaggiamento
│       │               └── notes/                  # Tab Note di campagna
│       ├── androidMain/
│       │   ├── assets/5E_CharacterSheet_Fillable.pdf
│       │   ├── AndroidManifest.xml
│       │   └── kotlin/it/dnd/scheda/
│       │       ├── MainActivity.kt
│       │       └── platform/
│       │           ├── PlatformStorage.android.kt
│       │           └── PdfSheetExporter.android.kt
│       └── desktopMain/
│           ├── resources/5E_CharacterSheet_Fillable.pdf
│           └── kotlin/it/dnd/scheda/
│               ├── Main.kt
│               └── platform/
│                   ├── PlatformStorage.desktop.kt
│                   └── PdfSheetExporter.desktop.kt
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

### Architettura e persistenza

Il progetto è strutturato a livelli in `commonMain` (`domain`, `data`, `platform`, `ui`): tutta la logica di dominio, le regole 5e, la serializzazione JSON e il mapping dei campi PDF risiedono in moduli puri e condivisi. Le funzionalità specifiche di piattaforma (persistenza, selezione file/immagini, import/export JSON ed esportazione PDF) sono astratte tramite `it.dnd.scheda.platform.PlatformBridge` (`expect fun rememberPlatformBridge()`):

- **Desktop**: i dati vengono salvati nella directory `~/.dnd_scheda/` (`characters.json`, `settings.json` e sottocartella `portraits/`).
- **Android**: i dati vengono salvati tramite `SharedPreferences` (`character_roster` e `app_settings`) e i ritratti importati nella memoria interna dell'app; i file JSON/PDF utilizzano lo Storage Access Framework (`ActivityResultContracts`).

---

## Requisiti ed esecuzione

### Prerequisiti

- **JDK 17** (es. Eclipse Temurin 17)
- **Android SDK** con API `34` (necessario solo per compilare il target Android)

### Avvio su Desktop (JVM)

```bash
./gradlew :composeApp:run
```

### Build Android

Compilazione APK di debug:

```bash
./gradlew :composeApp:assembleDebug
```

Compilazione APK di release firmato:

```bash
./gradlew :composeApp:assembleRelease
```

> La configurazione `release` richiede il keystore `dnd-scheda.jks` nella root del progetto (alias `release`) e le proprietà `STORE_PASSWORD` e `KEY_PASSWORD` definite in `local.properties` oppure come variabili d'ambiente.

### Pacchetto Windows (`.exe`)

Su Windows è possibile generare l'installer nativo con:

```powershell
.\gradlew.bat :composeApp:packageExe
```

L'eseguibile viene generato in `composeApp/build/compose/binaries/main/exe/`.

---

## Release automatiche (CI/CD)

Il workflow GitHub Actions (`.github/workflows/release.yaml`) si attiva automaticamente al push di un tag nel formato `v*` (es. `v1.1.7`):

1. Estrae la versione dal tag (`APP_VERSION`).
2. Compila l'APK Android firmato (`Adventure-5eCharacterSheet.apk`) su `ubuntu-latest` utilizzando i secrets `KEYSTORE_BASE64`, `STORE_PASSWORD` e `KEY_PASSWORD`.
3. Compila l'installer Windows (`.exe`) su `windows-latest`.
4. Pubblica entrambi gli artefatti nella relativa **GitHub Release** con note di rilascio generate automaticamente.
