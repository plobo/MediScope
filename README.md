# MediScope AI

A production-quality Android application for browsing and searching diseases,
reading symptoms/causes/treatments, watching educational videos, generating AI
summaries, and saving favorites for offline access.

> **Medical Disclaimer:** All information is for educational purposes only and
> is **not** medical advice.

Built to demonstrate Senior/Staff Android engineering: Kotlin, Jetpack Compose,
Material 3, Clean Architecture + MVVM, a provider-agnostic API layer, an
offline-first Room cache, Hilt DI, and a full test suite.

---

## Screenshots

| Home | Search | Details — Overview |
| --- | --- | --- |
| ![Home](docs/screenshots/home.png) | ![Search](docs/screenshots/search.png) | ![Details overview](docs/screenshots/details_overview.png) |

| Details — Parsed symptoms | Favorites |
| --- | --- |
| ![Details symptoms](docs/screenshots/details_symptoms.png) | ![Favorites](docs/screenshots/favorites.png) |

All screens above show **live data** fetched from Wikipedia at runtime (see
[Data source](#data-source) below) — nothing pictured is mock/placeholder data.

---

## Tech stack

| Concern | Choice |
| --- | --- |
| Language / UI | Kotlin, Jetpack Compose, Material 3 (dynamic color) |
| Architecture | Clean Architecture + MVVM + Repository pattern |
| DI | Hilt |
| Persistence | Room (offline-first) + DataStore |
| Networking | Retrofit + OkHttp + Kotlinx Serialization |
| Async | Coroutines, Flow / StateFlow |
| Navigation | Navigation Compose |
| Images | Coil |
| Background | WorkManager (Hilt worker factory wired) |
| Tests | JUnit5, MockK, Turbine, Room testing, Compose UI test, Hilt test runner |

Minimum SDK 26 · Target/Compile SDK 35 · JDK 17.

---

## Architecture

```
UI (Compose)  →  ViewModel  →  UseCase  →  Repository (interface)
                                                 │
                                     ┌───────────┴───────────┐
                                     │  Remote (providers)    │
                                     │  Local (Room cache)    │
                                     └────────────────────────┘
```

Business logic depends only on **interfaces** (`DiseaseRepository`,
`HealthContentProvider`, …) — never on Retrofit, Room, or a concrete API.

### Package layout (single module, layered)

```
com.mediscope.ai
├── core/            Result/Resource, AppError, DispatcherProvider, NetworkMonitor
├── domain/          model · repository (interfaces) · usecase   ← pure Kotlin
├── data/
│   ├── remote/      api (Retrofit) · dto · provider (the swappable API layer)
│   ├── local/       Room database, entities, DAOs, type converters
│   ├── mapper/      DTO/Entity ↔ domain mappers, error mapping
│   └── repository/  offline-first repository implementations
├── di/              NetworkModule · DatabaseModule · RepositoryModule
│                    ProviderModule · DispatcherModule
└── ui/              theme · navigation · components · home · search
                     · details · favorites (screens + ViewModels)
```

> The spec calls for a modular codebase. This project uses a single Gradle module
> with strictly layered packages so it opens and builds immediately. Promoting to
> multi-module (`:core`, `:domain`, `:data`, `:feature-*`) is mechanical because
> the layers already have no illegal dependencies — see
> [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## The provider abstraction (why this design scales)

Every external source implements one contract:

```kotlin
interface HealthContentProvider {
    val id: String
    suspend fun getPopular(): List<Disease>
    suspend fun search(query: String): List<Disease>
    suspend fun getByName(name: String): Disease?
}
```

Implementations: `WikipediaDiseaseProvider` (active — see below),
`ApiNinjasDiseaseProvider`, `MockProvider` (offline fallback), and ready-to-fill
`OpenFDAProvider`, `WHOProvider`, `NIHProvider`.

The **active** provider is selected in exactly one place — `ProviderModule`:

```kotlin
@Provides @ActiveProvider
fun provideActiveProvider(wikipedia: WikipediaDiseaseProvider): HealthContentProvider = wikipedia
```

Swapping providers is a one-line binding change. No ViewModel, UseCase, or
Repository code changes.

Media sources (videos, images, AI summaries) are abstracted the same way via
`VideoProvider` / `ImageProvider` / `SummaryProvider`.

### Data source

The spec's original design assumed an "API Ninjas Disease API." In practice
**API Ninjas has no disease/medical-condition endpoint** — `/v1/disease` returns
`404`. `ApiNinjasDiseaseProvider` and its key remain in the codebase (correctly
implemented against the documented contract) as a drop-in example, but it isn't
wired as active because there's no real endpoint to call.

The active provider is **`WikipediaDiseaseProvider`**, backed by the free,
key-free MediaWiki API:

- **Search** (`generator=search`) returns real article matches for any query,
  including multi-word/colloquial phrases (e.g. "brain stroke" → *Stroke*,
  *Intracerebral hemorrhage*, *Brain ischemia*, …).
- **Detail lookup** fetches the full article with `exsectionformat=wiki`, then
  parses `== Section ==` markers to extract **Symptoms, Causes, Treatments,
  Prevention, Risk factors, Complications** out of the prose.
- Requests carry a descriptive `User-Agent` — Wikipedia returns `HTTP 403` to
  OkHttp's default UA (`okhttp/x.y`), so this is required, not cosmetic.

This is prose-derived data, so extraction is **best-effort**: overview/causes/
treatments/prevention are reliably good; symptoms are clean when the article's
lead sentence lists them (most do); risk factors/complications are hit-or-miss
depending on how a given article is structured. For clinical-grade structured
data, swap in a licensed medical API — same one-line `ProviderModule` change.

---

## Offline-first strategy

The Room database is the **single source of truth**. Every read observes the DB
and triggers a best-effort remote refresh:

1. Emit `Loading`.
2. Stream cached rows from Room (merged with favorite state).
3. If the cache is stale/empty, fetch from the active provider.
4. Save fresh data to Room → the observed flow re-emits automatically.
5. On network failure, cached data keeps showing; an error surfaces **only**
   when there is nothing cached to fall back to.

Cache freshness is tracked per key in `CacheMetadataEntity` (6-hour TTL).

---

## Getting started

1. Open the project in **Android Studio** (Ladybug or newer). Let it sync — it
   will download the Gradle distribution and generate the wrapper on first sync.
2. Copy `local.properties.example` → `local.properties` and set `sdk.dir`.
3. **No API key is required** — the active provider (Wikipedia) is free and
   key-free out of the box. Run the `app` configuration and disease data loads
   for real immediately.
4. (Optional) Add `YOUTUBE_API_KEY` to `local.properties` for real educational
   videos on the Details screen (YouTube Data API v3). Without it, videos fall
   back to `MockVideoProvider`. `API_NINJAS_KEY` is also supported for parity
   with the spec but is unused by the active provider (see
   [Data source](#data-source)).

### Build & test from the CLI

```bash
./gradlew assembleDebug     # build
./gradlew testDebugUnitTest # JUnit5 unit tests (use cases, mappers, providers, ViewModels)
./gradlew connectedCheck    # instrumented tests (Room DAO, Compose UI) — needs a device/emulator
```

---

## Testing

- **Unit (JVM, JUnit5):** use cases, mappers, `MockProvider`, ViewModels
  (Turbine + MockK, `MainDispatcherExtension` swaps `Dispatchers.Main`).
- **Instrumented:** Room DAO round-trips (in-memory DB), Compose UI
  (`DiseaseCard`), `HiltTestRunner` wired for injected UI tests.

---

## Known limitations

- **Multi-word/colloquial search queries** (e.g. "brain stroke") can return "No
  results found" even though Wikipedia has a matching article ("Stroke"). The
  offline cache is filtered by substring match against the cached article
  *title*, so a query must share a substring with the title it should surface.
  Single terms and close matches (`stroke`, `asthma`, `diabetes`, `covid`) work
  reliably. Fix in progress: show the provider's actual search results directly
  rather than re-filtering them through the local cache query.
- **Categories are unlabeled** ("General" for everything) — Wikipedia doesn't
  return a medical category, so `DiseaseCategory` isn't populated from real
  data yet. The Categories chips on Home are currently decorative.
- **"Popular" is a fixed 20-title seed**, not an exhaustive disease list —
  Wikipedia has no such endpoint. Use Search to reach anything else.

---

## Feature checklist (from the spec)

- [x] Home: popular diseases, categories, search entry, recently viewed
- [x] Search: partial search, debounce, recent history, offline search
- [x] Details: overview, symptoms, causes, treatments, prevention, risk
      factors, complications, medications, videos, images, AI summary,
      favorite, share
- [x] Favorites: Room-persisted, available offline
- [x] Provider abstraction with Hilt-selected active binding
- [x] Offline-first repository with cache metadata
- [x] Material 3, dark mode, dynamic color, accessibility semantics
- [x] Hilt modules: Network, Database, Repository, Provider, Dispatcher
- [x] Unit + UI + integration tests
