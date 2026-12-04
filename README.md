# Solina Kids — سولینا کودک

Educational game app for kids: reading, writing and math in **Persian, Arabic and
English**, from preschool (level zero) up to grade 6 — plus brain games, stories,
a religious section and drawing. Offline, no ads, no account, no internet needed.

- Kotlin + Jetpack Compose + Material 3 Expressive (Solina design language)
- Package: `app.solina.kids` — minSdk 26, targetSdk 35, version 0.1.0
- Persian-first RTL, Vazirmatn for FA/AR, Baloo 2 (round kid font) for EN
- Progress (stars, unlocked grades) stored locally with DataStore
- TextToSpeech reads letters, words, stories and duas aloud in the chosen language

## Phase 1 — what is in this build

**Flow:** language picker → Home (7 section cards + videos + garden) → grade picker
(preschool + grades 1–6) → 6 lessons per subject → lesson screens.

- **Reading** — phonics-first (not alphabet order): frequent sounds first, shape
  families (ب پ ت ث share one body), all 4 letter forms for FA/AR from day one,
  vowel marks shown fully for ages 4–7 and faded by grades 3–4. Letter + example
  word + emoji picture + TTS, then a quiz (letter / word). Two engines: EARLY
  (preschool–grade 2: audio-first, 5-question rounds) and LATER (grades 3–6:
  child reads, 8-question rounds). Pass = 80% correct. No timer, no score
  deduction, no streaks. Reading and math levels are independent.
- **Writing** — trace → copy (faint guide) → write from memory, with a start dot
  and stroke direction. High tolerance, praise for effort, never a fail.
- **Math** — real objects → pictures → symbols. Preschool counting 1–10; grades
  1–2 +/− to 100; grades 3–4 ×/÷ + fractions; grades 5–6 multi-digit ×/÷ +
  fractions/percent. Lessons are 5–10 minutes; rounds 60–120 seconds, 5–8 items.
- **Brain games (هوش و حافظه)** — 4th section, extracurricular, no grade:
  Memory Match (4–12 cards), Pattern completion, Attention (odd one out),
  Logic/IQ. 6 stages each; Easy (4–6y) / Medium (7–9y) / Hard (10–12y).
  First 3 stages free; stages 3–5 need Unlock All only.
- **Stories & Books** — 5th section, in-app library, offline, all 3 languages
  with in-story language switch. Preschool–grade 2: short picture stories with
  read-aloud + word-by-word highlight. Grades 3–4: short stories/fables +
  comprehension questions. Grades 5–6: longer stories, 2 chapters, bookmark /
  resume. 9 original sample stories (3 per band, written for this app, no
  copyrighted text). Finishing a story earns stars.
- **Religious (دینی)** — 6th section, offline, Arabic text never altered.
  Three libraries: **Quran** (short Juz 30 surahs only: Fatiha, Kawthar, Ikhlas,
  Falaq, Nas — Arabic + simple Persian translation + simple English meaning,
  per-verse Arabic TTS, memorize mode hide/reveal); **Nahj al-Balagha** (4 short
  hikam for kids + simple translation + one-line explanation, in FA/AR/EN);
  **Mafatih al-Jinan** (Dua al-Faraj, Tasbih Fatima, short dhikr + translations).
  Plus wudu + prayer taught step-by-step, 3 prophet/Imam stories, 5 ethics
  questions (honesty, kindness). Structure allows a **4th book** to be added
  easily (`religiousBooks` registry).
- **Drawing** — 7th section, separate home card, **completely free (no payment
  lock)**. Free drawing (white canvas, 3 brush sizes, eraser, happy colour
  palette, Undo, clear all, save to in-app gallery) + colouring (6 vector
  designs: fish, flower, car, sun, butterfly, house; tap-to-fill or brush).
  Saved drawings are stored on-device (PNG + gallery with view/delete/continue)
  and earn a star.
- **Videos** — Media3/ExoPlayer. Phase 1 has 3 sample video lessons
  (reading/writing/math) as animated Compose/Canvas lessons with big
  play/pause/repeat/mute controls; real `.mp4` files go in `assets/video/`
  later via `VideoLesson.assetFile`.
- **Multimedia (Phase 1)** — Pictures: bundled emoji illustrations per
  letter/word (`letterEmoji()`); real photos later via the `letterImageRes()`
  slot. Audio: Android TTS per language (fa/ar/en) with speed + repeat;
  `AudioEngine` plays `assets/audio/{lang}/{id}.mp3` when present, else TTS
  fallback — the UI never knows which backend spoke. Stories have read-aloud.
  Language switch changes audio/video/picture language (same concept, caption
  in the chosen language). No YouTube, no internet.
- **Customise** — open to kids too (big buttons, NOT behind the parent gate);
  purchase/parent settings stay behind the gate. Font (Vazirmatn FA/AR, Baloo 2
  round for EN, system default), font size (small 0.85 / medium 1.0 / large 1.15 /
  extra-large 1.3), bold on/off, speech rate (0.75/1.0/1.25), 6 themes (Solina
  purple default, blue, green, pink, orange, dark), accent colour + background
  colour pickers, per-section card colour + icon (7 sections, 3 icon choices
  each), sound/music/animations toggles, reset-to-default. All in DataStore,
  applied instantly, survives restart.
- **Log** — inside the Parent area, behind the parent gate. Child activity log
  (chronological, Jalali date + time: finished lessons, stars, quiz results,
  stories read, brain games, play duration, purchases, settings changes),
  filterable by section and by child (Phase 1 has one profile `child1`; the
  field is already stored). Technical log alongside (errors, e.g. failed
  purchase, audio error). On-device only (DataStore `solina_kids_log`),
  clear + export/share-as-text buttons, **never auto-sent** (child privacy).
- **Security** — see the Security section below.

## Languages — trilingual checklist ✅

Every UI string, menu, button, setting, message, store page, parent page, log
page and customise page exists in **all 3 languages** (Persian, Arabic,
English). Verified: `AppStrings` has the same 188 fields in `stringsFa`,
`stringsAr` and `stringsEn`, with zero values left in another language
(only the brand name "Solina Kids" is the same everywhere, on purpose).

- **Direction:** FA and AR are fully RTL (mirrored layout, RTL navigation);
  EN is fully LTR. The switch happens in `MainActivity` from the chosen
  language and applies instantly.
- **Fonts:** Vazirmatn for FA/AR (correct Arabic-script joining), Baloo 2
  (round kid font) for EN — the theme picks the font from the language
  (`Theme.kt: fontFamilyFor`), and the user can still override it in Customise.
- **Content in all 3 languages:** letters + example words (32 FA / 28 AR /
  26 EN), math word problems, brain-game titles/descriptions, all 9 stories
  (full text fa/ar/en), Quran (Arabic original + FA translation + EN simple
  meaning; AR needs no translation of Arabic text), Nahj wisdoms (FA/EN
  translation + AR/FA/EN explanation), duas (FA/EN translation), wudu/prayer
  steps, prophet stories, ethics questions, colouring design names, video
  titles/descriptions.
- **Voice guide:** TTS locale per language (`fa-IR` / `ar` / `en-US`); every
  instruction is spoken (essential for pre-readers).
- **Switch:** language can be changed from inside the app (Home → language
  button), no phone-language change needed; the choice is saved in DataStore
  and applies to the whole app at once.

## Design — Solina design language

- **Palette:** expressive purple `#7C4DFF` (default primary) + pink `#FF6EC7`,
  yellow `#FFC93C`, green `#2ECC71`, blue `#40C4FF` on a soft lavender
  background `#F6F1FF`. Themes in Customise repaint the same language
  (blue/green/pink/orange/dark) instead of breaking it; dark and light themes
  are both first-class.
- **Shapes — squircle:** every card and button is a superellipse (rounded
  square, `ui/theme/Design.kt: SquircleShape`), not a plain rounded rectangle.
  Big cards use large squircles, buttons use the same shape.
- **Frosted glass:** home section cards are translucent (`GlassCard`, surface
  62% + soft light border) sitting on a soft purple→pink gradient background.
  (Compose has no true backdrop blur — translucency + border is the honest
  approximation, documented here, not claimed as real blur.)
- **Fluid wave:** an animated sine wave (`WaveHeader`) tops Home; it freezes
  when animations are turned off in Customise. A gradient wave divider
  separates the garden from the sections.
- **Material 3 Expressive:** big round cards, soft shadows (6dp), large
  typography, smooth transitions. Icons are round and kid-friendly but
  professional.
- **Persian-first:** Vazirmatn, RTL, and **Jalali dates** in the Parent area
  and the Log (`data/JalaliDate.kt`, verified: 2026-12-02 = 11 Azar 1405).
- **Worlds:** each section keeps its own feel inside one theme — reading 🌳
  forest, writing 🌊 sea, math 🚀 space — unified by the Solina purple.

## Monetization — the 8 plans (no bundles, no subscriptions)

| Product ID | Opens |
|---|---|
| `solina_kids_grade_0` | Preschool pack (reading + writing + math, grade 0) |
| `solina_kids_grade_1` | Grade 1 pack |
| `solina_kids_grade_2` | Grade 2 pack |
| `solina_kids_grade_3` | Grade 3 pack |
| `solina_kids_grade_4` | Grade 4 pack |
| `solina_kids_grade_5` | Grade 5 pack |
| `solina_kids_grade_6` | Grade 6 pack |
| `solina_kids_unlock_all` | Everything (all grades + brain games) |

Rules: each pack opens only its own grade (all 3 subjects). Unlock All opens
everything. **First 3 lessons of every subject/grade are free** (lessons 1–3);
lessons 4–6 are locked (lock icon + buy button → store). Brain games: first 3
stages free; stages 4–6 need **Unlock All only** (grade packs do NOT open them).
Drawing is completely free. **No real prices in code** — only product IDs +
lock logic; prices come from the Cafe Bazaar / Play panel at launch (no Rial
figure was verified for any Iranian kids app — never copy one from memory).

**Payment architecture:** swappable `BillingProvider` interface
(`data/Billing.kt`). Phase 1: Google Play `BillingClient` implementation +
`FakeBillingProvider` (test/offline, simulates purchase with a delay, stores
the purchase encrypted) as default. For Iran, a `BazaarBillingProvider`
implementing the same interface replaces it — no UI/logic changes.

**Next step for real payment:** create the 8 products in the Bazaar (or Play)
panel with exactly these IDs, set their prices there, swap
`BillingProviderFactory` to the store provider (`testMode = false`), and test
one real purchase. No real key, no real payment, no release in Phase 1.

## Security — what is done, what is not (honest)

**Done in Phase 1:**
- **App lock (optional, default OFF):** in Parent Settings, behind the parent
  gate. Fingerprint/face via `BiometricPrompt` (if the device has it) or a
  4-digit PIN as fallback. Default off so the child enters without friction;
  the parent turns it on if wanted. A wrong PIN is allowed 5 times, then the pad
  locks for 30 s, 60 s, 120 s … (max 15 min). The parent gate (a × b + c
  question, new question after every miss, 30 s+ lock-out from the 3rd miss) for
  purchases/settings/log is separate and **always on**. On a phone with no
  sensor, only the PIN pad is shown — the app never breaks.
- **Encrypted sensitive data:** purchases + PIN + app-lock flag live in
  `SecureStore` — `EncryptedSharedPreferences` backed by Android Keystore
  (AES256-GCM). The PIN itself is never stored, only its SHA-256 hash. If the
  encrypted file cannot be opened it is reset once (purchases are re-read from
  the store at launch); only if that fails too does it fall back to plain prefs
  (rare; the app keeps working). Android backup is off (`allowBackup=false`) so a
  restored backup can never carry a file whose Keystore key is gone. Stars/progress are not sensitive and stay in plain DataStore.
- **R8 / ProGuard:** `isMinifyEnabled = true` + `isShrinkResources = true` in
  the release build. The app's own code is **not** kept (so AntiTamper /
  SecureStore / Billing are really obfuscated); `app/proguard-rules.pro` only
  keeps Tink for EncryptedSharedPreferences. CI also
  builds the release APK to prove R8 does not break the build.
- **Runtime signature check:** `data/AntiTamper.kt` compares the APK's
  signing-certificate SHA-256 with the Solina release key(s). In Phase 1 the
  expected set is **empty** (no release keystore exists yet), so the check is
  skipped and logged — debug testing on the POCO F3 never breaks. Before the
  first release, put the release keystore's SHA-256 in
  `EXPECTED_SIGNATURE_SHA256` (a set — one hash per distribution channel: for
  Google Play with Play App Signing use the *app signing key* hash from the Play
  Console, for Bazaar/Myket your own keystore, from `apksigner verify --print-certs`); a
  re-signed APK will then be closed with a polite message.
- **Root / unofficial-installer detection:** trusted installers are Play,
  Cafe Bazaar and Myket; only real `su` files count as root (custom ROMs with
  `test-keys` are no longer flagged); debug builds skip the installer check.
  Warns the parent in the Parent area, logs a technical event, and **disables
  purchases** while risky. It
  never fully locks the app, so testing on a real device is not broken.
- **Purchases:** only trusted from the store itself (Play/Bazaar callbacks +
  acknowledgement). The app never trusts a local flag alone. Fake (free)
  purchases exist **only in debug builds** (`testMode = BuildConfig.DEBUG`);
  owned products are re-read from the store at every launch.
- **Text copy: always disabled** (no selectable text, no TextFields in the
  app). **Screenshots: blocked by default** (`FLAG_SECURE`); the parent can
  allow them with the "Allow screenshots" switch in Parent Settings (behind
  the gate), stored in DataStore, applied live with no restart. **Testing
  note: with the default setting, screenshots cannot be taken on the phone —
  this is intentional, not a bug.** Sharing (e.g. the parent report) uses an
  in-app Share button, never a system screenshot.

**NOT done / honest limits:**
- This repository is public: anyone can build the app from source with the
  purchase checks removed. If paid content matters, keep the paid lesson
  content out of the public repo (or make the repo private).
- "100% unmoddable" does not exist on Android. These layers make modding
  meaningfully harder; they do not claim the impossible.
- Full server-side purchase verification (Play RTDN / Bazaar verify API) needs
  a backend — Phase 2. Today the store SDK's own verification is the check.
- The signature check is inactive until the release keystore hash is added.
- Background music toggle exists in Customise, but there is no music player
  in Phase 1 (reserved).

## Joy & Play

- **Mascot:** Lino the fox (🦊 "لینو") guides, encourages, celebrates and
  gently guides mistakes — never blames. He waves on Home, wiggles, and
  celebrates with confetti.
- **Celebration:** confetti + stars after correct answers; a bigger
  celebration (balloons) on finishing a stage. Wrong answers are never
  punished: amber + "try again" with a smile — no sad sounds, no harsh red.
- **Motion & sound:** buttons grow on touch; smooth screen transitions;
  characters blink/wiggle; animations can be turned off in Customise (for
  sensitive kids).
- **Mini-game framing:** every exercise is a small game — math = help Lino
  collect apples; reading quiz = open the magic door with the right word.
- **Collection:** a garden on Home grows with total stars (🌱 → 🌷 → 🌳).

## Sources (religious text)

- Quran Arabic: `api.alquran.cloud/v1/surah/{n}/quran-uthmani` (Tanzil
  Uthmani); Persian: `fa.ansarian`. Verified 2026-12-02. Arabic text is never
  edited. Only 5 surahs in Phase 1; the rest of Juz 30 comes in Phase 2 after
  the same API verification.
- Dua al-Faraj: verified 2026-12-02 against three matching sources
  (ar.wikipedia.org/wiki/دعاء_الفرج, al-islam.org, almaaref.ch).
- Nahj al-Balagha hikmah numbers are the commonly cited ones — **re-check
  against a printed Nahj before release**. Dua al-Ahd is NOT included (not
  verified) — Phase 2 after verification against the Mafatih text.
- English Quran meanings are simple English renderings of these famous short
  verses, labelled as meanings, not a formal translation.

## Reading & writing content for grades 1–2

Grade 0 stays letters-only. From grade 1 the lessons are different (data in
`data/WordContent.kt`, games in `data/WordQuestions.kt` and
`ui/screens/WordReadingScreen.kt`):

| Grade | Lessons 1–4 (one picture theme each: animals, food, family & body, around me) | Lesson 5 | Lesson 6 |
|---|---|---|---|
| 1 — words (32, three languages, fully vocalized) | learn the words, then "which word matches the picture?" | build the word from scrambled letters | listen and tap the right picture |
| 2 — sentences (20, built from the grade-1 words) | read the sentences, then fill the missing word | build the sentence from scrambled words | which sentence matches the picture? |

Writing for grades 1–2 (lessons 1–4) traces the words of the same themes
(short words in grade 1, longer ones in grade 2). Wrong choices for a sentence
come from the same theme only, so two answers can never both be right.
All text was written for this app; **have the Arabic reviewed by a native
speaker** before release.

### Reading for grades 3–6 (short texts)

`data/Passages.kt` has 6 original texts for grades 3–4 and 6 for grades 5–6
(science, health, safety, nature, Ibn Sina), each in FA/AR/EN with 4
comprehension questions. Lessons 1–6 = the 6 texts: read or listen, then
answer. Odd grades (3, 5) get the first 3 questions, even grades (4, 6) get
all 4 (the last one needs a little thinking).

Writing for grades 3–6 (`data/WritingVocab.kt`): lesson N practises five key
words of reading text N — trace, copy, then write from memory (spelling). Long
words shrink so they fit the board.

## Tests

Local JVM unit tests (no device): `./gradlew testDebugUnitTest` — unlock rules,
PIN / parent-gate lock-out, signature + installer rules, trilingual string
completeness, Jalali date. CI runs them on every push; Android lint runs as a
report only.

## Build

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
# Release (R8 check, unsigned): ./gradlew assembleRelease
```

CI builds the debug APK (artifact `SolinaKids-debug`) and the release APK
(R8 check) on every push to `main`. **No GitHub Releases are published —
test APK only, per the standing rule.** If the local build fails on this VM
(the Gradle wrapper cannot download through the proxy; use the pre-seeded
Gradle dist or rely on CI), the CI run is the source of truth.

## Phase 2 (not done yet)

- Recorded native-speaker audio files (`assets/audio/{lang}/{id}.mp3` slots
  ready), real photos (`letterImageRes()` slot ready), real `.mp4` videos
  (`VideoLesson.assetFile` slot ready)
- Rest of Juz 30 (same API verification), Dua al-Ahd (after verification)
- More stories (library structure is ready for more), more brain-game stages
- Multiple child profiles (log already has a `child` field + filter UI)
- Parent dashboard, background music player
- Full server-side purchase verification (Play RTDN / Bazaar verify API)
- Release keystore + `EXPECTED_SIGNATURE_SHA256` filled in + signature-check test
- Device test on POCO F3 (all flows, fingerprint lock on a real sensor, TTS
  in all 3 languages, install-over behaviour)

## More content (stories, values, brain games, word problems)

- `data/StoriesMore.kt`: 6 extra original stories (2 per band) in FA/AR/EN.
- `data/StoriesMore2.kt`: 6 more original stories (2 per band).
- `data/ReligiousMore.kt`: 2 more prophet stories and 10 more values questions. Retold in our own words; **no Quran/hadith/dua Arabic text** is hand-written here — that must be copied from a verified source.
- `data/BrainGames.kt`: more memory symbols, odd-one-out pairs and category groups.
- `data/WordProblems.kt`: story problems for grades 2–5 (add/subtract, groups, sharing, time, area, perimeter, discount, average, speed), mixed ~30% into math rounds.
- Tests: `MoreContentTest.kt` checks every story/question is complete in all languages and word-problem answers are valid.

## Placement ("Find my level")

`data/Placement.kt` + `ui/screens/PlacementScreen.kt`: a short adaptive maths check from Home. One grade up per correct answer, one retry per grade, stops after two misses in a row. It only **suggests** a starting grade (saved, shown on Home) and sends the child to the normal grade list — it never unlocks anything, so purchases and progress rules stay intact.

## Worksheets (کاربرگ)

`data/Worksheets.kt` + `ui/screens/WorksheetScreen.kt`: original matching worksheets generated from the app's own data (picture ↔ word, problem ↔ answer) for every grade, with unlimited new sheets. We do **not** copy worksheets from other websites: they are almost always copyrighted and cannot be shipped in a paid app. Coloring, brain games and stories remain separate sections.
