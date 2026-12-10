# ⚔ Ceh pustolovcev

Android aplikacija (Java + XML) za 1. nalogo pri predmetu Mobilne aplikacije.
Rdeča nit: **fantazijski ceh pustolovcev**. Najprej ustvariš junaka, nato upravljaš oglasno tablo nalog.

## Zasloni

1. **MainActivity – ustvarjanje junaka**: vpišeš ime, izbereš razred, težavnost in opremo, nato vstopiš v ceh.
2. **TablaNalogActivity – oglasna tabla**: dodajaš naloge z rokom in nagrado, jih označiš kot opravljene, odstraniš ali si nastaviš opomnik.

## Komponente iz lekcij

| Lekcija | Kje v aplikaciji |
|---|---|
| Gumb in dodajanje poslušalca | `btnPozdravi` / `btnPocisti` z `setOnClickListener`, EditText → TextView |
| Odpiranje novega Activitija | `Intent` z `putExtra` iz MainActivity v TablaNalogActivity, `finish()` za vrnitev |
| Layouts | `FrameLayout`, `ScrollView`, navpični in vodoravni `LinearLayout` (z `layout_weight`), `ConstraintLayout` v `item_naloga.xml` |
| Spinner | izbira razreda in nagrade (`ArrayAdapter`, `string-array`) |
| CheckBox in RadioButton | oprema (več izbir), težavnost (`RadioGroup`, ena izbira) |
| RecyclerView in Adapter | seznam nalog: `NalogaAdapter`, `ViewHolder`, `LinearLayoutManager` |
| Toast in Stringi | Toast sporočila ob dejanjih, vsa besedila v `strings.xml` (s parametri `%1$s`) |
| Notifications | `NotificationChannel`, dovoljenje `POST_NOTIFICATIONS`, `NotificationCompat`, `PendingIntent` |
| Posebni učinki – Glow effect | `EdgeGlowView`: robni sij v barvi razreda in ob opravljeni nalogi |
| DatePicker | `DatePickerFragment` (`DialogFragment` + `DatePickerDialog`), Fragment Result API |

## Zagon

Odpri mapo v Android Studiu, počakaj na Gradle Sync in zaženi na emulatorju ali telefonu (Android 8.0+).
