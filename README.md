<p align="center">
  <img src="docs/images/icon.svg" width="160" alt="Cuidado Diario icon: a white and orange capsule on dark green">
</p>

<h1 align="center">Cuidado Diario</h1>

<p align="center">
  <b>The pill alarm for two older adults, and the answer to "have I taken it already?"</b>
</p>

<p align="center">
  <a href="https://github.com/SebastianVillegasVelasquez/cuidado-diario/actions/workflows/ci.yml"><img src="https://github.com/SebastianVillegasVelasquez/cuidado-diario/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI status"></a>
  <img src="https://img.shields.io/badge/Kotlin-075C33?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-075C33" alt="Jetpack Compose with Material 3">
  <img src="https://img.shields.io/badge/minSdk-26-075C33" alt="Minimum SDK 26">
  <img src="https://img.shields.io/badge/status-MVP_complete-FFB02E" alt="Status: MVP complete">
</p>

<table align="center">
  <tr>
    <td align="center"><img src="docs/images/alarm.png" width="200" alt="Full-screen alarm at 2:00 p. m. for Vitamina D, with a large green button and an orange snooze button"><br><b>Alarm</b></td>
    <td align="center"><img src="docs/images/today.png" width="200" alt="Doses of the day: one taken at 8:02 a. m., one snoozed and one pending"><br><b>Today</b></td>
    <td align="center"><img src="docs/images/medications.png" width="200" alt="List of pills with buttons to change and remove each one"><br><b>My pills</b></td>
    <td align="center"><img src="docs/images/add-medication.png" width="200" alt="Form with the name of the pill and plus and minus buttons for the time"><br><b>Add a pill</b></td>
  </tr>
</table>

<p align="center"><sub>The running app on an Android 17 emulator, with sample data.</sub></p>

> [!IMPORTANT]
> The MVP is complete, but not yet proven on real phones. Do not rely on it for real pills until the
> [phone checks](#status) are done.

## Status

| Stage | State |
| --- | --- |
| Alarm proof: rings on time over the lock screen | Done on the emulator |
| Rules, database and rescheduling | Done |
| Screens and accessibility | Done; a full TalkBack pass is missing |
| Review of every requirement | Done: [results](docs/verificacion.md) (Spanish) |
| Checks on the two real phones | **Pending** |
| Two weeks of real use | **Pending** |

Of the 21 functional requirements, 19 are proven by automated tests or on the emulator. The rising volume (RF-08)
and the Spanish voice (RF-09) are built, but still have to be heard on a phone.

## Who it is for

Cuidado Diario was built for two older adults in one family who take several pills a day at different times.
Each uses the app on their own Android phone, in Spanish. There is no caregiver panel and nothing to sign in to.

They had two problems:

1. **Missing the time.** A small notification is easy not to hear, not to see or to swipe away.
2. **Forgetting whether a pill was taken.** This one is riskier, because doubt can lead to a repeated or a
   skipped dose.

## What it does

- Keeps a list of pills. Each has a name and a time, and repeats every day.
- Rings with rising volume, vibration and a Spanish voice that says the time and the name of the pill.
- Covers the lock screen with two answers: **Ya la tomé** (I took it) and **Posponer** (snooze).
- Snoozes for 10 or 15 minutes, at most three times. An unanswered alarm snoozes itself after three minutes.
- Shows today's doses with their state and the time each one was confirmed. A mistake can be undone.
- Warns on the main screen when a missing permission would keep the alarm from being heard or seen.

Cuidado Diario **reminds and records; it does not give medical advice**. It never says whether a pill should be
taken. A dose nobody answered is "Sin confirmar" (unconfirmed), never "not taken", because the app cannot know.

## Why the design is this simple

Someone may be reading the alarm half asleep, without glasses, while it rings. Each choice removes something
they would otherwise have to work out.

| Decision | Reason |
| --- | --- |
| One question per screen | The alarm asks "did you take it?". The main screen answers "which ones are left?". |
| Two buttons on the alarm | The snooze length is a setting, so nobody has to choose between times while it rings. |
| Green only ever means "taken" | A color with one meaning can be trusted. Even Save is not green. |
| Orange for snooze, not red | Red reads as danger or cancel. Dark green and light orange also differ in brightness, which helps people who confuse red and green. |
| Color, icon and word together | No state depends on color alone. |
| Text from 22 sp, main buttons from 96 dp | Both grow with the system font size. Text contrast targets 7:1 or more. |
| Plus and minus buttons to set the time | Clock dials and wheels need precise gestures. |
| No hidden menus, swipes or long presses | What cannot be seen will not be found. |

The alarm also ignores touches for its first second, so taking the phone out of a pocket does not confirm a dose.

## Architecture

One Gradle module, four packages:

```mermaid
flowchart LR
    ui["ui<br/>Compose screens"] --> data["data<br/>Repository, Room"]
    alarm["alarm<br/>Scheduler, receivers, service"] --> data
    data --> domain["domain<br/>Rules and alarm planning"]
    ui --> domain
    alarm --> domain
    system["Android AlarmManager"] -- fires --> alarm
    data -. next alarm .-> alarm
```

| Package | Responsibility |
| --- | --- |
| `domain` | Dose states, limits, spoken phrase and alarm planning. Plain functions that receive the current time. |
| `data` | The Room database and `CareRepository`, the only way to change pills and doses. |
| `alarm` | Everything that touches Android to ring: exact alarms, foreground service, sound, voice and lock screen. |
| `ui` | The screens and the design system. |

### The central idea

`planAlarms()` takes the saved data and the current time, and returns what to save, what must be ringing and when
to wake up next. A fired alarm, an answer, a restart and a time zone change all go through that same function.

Android holds **one** alarm for all the doses: the earliest. There is no set of alarms to keep in step with the
database, so a lost event is repaired the next time the plan is calculated.

### Decisions that protect the alarm

| Decision | Reason |
| --- | --- |
| `AlarmManager.setAlarmClock()` instead of WorkManager | WorkManager does not guarantee an exact time. |
| A foreground service owns the sound | The alarm is heard even if its screen cannot open. |
| Data in device-protected storage | Android drops alarms on shutdown. They are restored after a restart, even before the first unlock. |
| Save first, then schedule | A confirmation survives if the process dies right after it. |
| The voice uses only installed offline voices | The name of a pill never leaves the phone. Without a Spanish voice, the tone still rings. |

## Why the code is this simple

The hard part of this app is ringing on time, every time. The complexity budget goes there, and everything else
stays small enough for one person to maintain.

| Left out | Why | When it would be worth adding |
| --- | --- | --- |
| Server, accounts and sync | Two people, two phones, no shared data. A network adds failures and exposes health data. | A relative needs to follow doses remotely |
| Several Gradle modules | Packages are enough of a boundary at this size. | Another app or team reuses the domain |
| Dependency injection framework | The `Application` class creates three objects. | The object graph becomes hard to follow |
| ViewModels | Room is the source of truth and screens observe it directly. | A screen gains state that must outlive it |
| Navigation library | Three screens in a line fit in an `enum`. | Deep links or branching flows appear |
| Separate database and domain models | They would be identical. The cost is that `domain` carries Room annotations. | Storage and rules need different shapes |

Simple does not mean untested. The planning rules are covered by unit tests, including midnight, restarts, clock
changes and two pills at the same time. Robolectric tests cover the database, the alarm flow and the screens.

## Privacy

The app does not request internet access. Its data is excluded from cloud backups and device transfers. The cost
is that the list has to be typed again on a new phone.

## Scope

Not included by design: caregiver panel, alerts to relatives, weekly schedules, end dates, stock and dosage.
Notes such as "before breakfast" and doctor-provided conditions are documented as a possible second phase.

Known limits:

- While the phone is in use in another app, Android shows a heads-up notification instead of the full screen. It
  has the same two answers, and the sound and voice are the same.
- Nothing rings while the phone is off. On startup, a dose up to 15 minutes late still rings; an older one is
  shown as unconfirmed.
- Some manufacturers restrict background apps. Check each phone as described below.

## Getting started

Requirements: Android Studio with Android SDK 37 and JDK 25 (Gradle daemon toolchain). The app runs on Android 8.0
(API 26) and later.

```sh
./gradlew installGitHooks   # formatting, static analysis and commit message checks
./gradlew installDebug      # install on a connected phone
```

### Preparing a phone

1. Open the app and fix any warning on the main screen.
2. On Xiaomi phones, allow autostart, showing on the lock screen and pop-up windows in the background, and set the
   battery saver to "No restrictions". The app cannot check these settings.
3. In **Mis pastillas**, tap **Probar alarma**, lock the phone and wait ten seconds.
4. Leave a real alarm set overnight before relying on the app.

### Commands

| Command | Description |
| --- | --- |
| `./gradlew spotlessApply` | Format the code |
| `./gradlew spotlessCheck detekt lintDebug` | Run all quality checks |
| `./gradlew testDebugUnitTest` | Run unit tests |
| `./gradlew koverHtmlReportDebug` | Generate the coverage report |
| `./gradlew connectedDebugAndroidTest` | Run instrumented tests on a device |

Commits follow [Conventional Commits](https://www.conventionalcommits.org).

## Documentation

The product documents are in Spanish:

- [Context and goal](docs/contexto-y-objetivo.md)
- [Functional requirements](docs/requisitos-funcionales.md)
- [Non-functional requirements and Android constraints](docs/requisitos-no-funcionales.md)
- [Design](docs/diseno.md)
- [Verification: what is proven and what is pending](docs/verificacion.md)

## License

[Apache 2.0](LICENSE)
