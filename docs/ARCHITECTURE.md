# Architecture notes

## Layer dependencies (enforced by convention)

```
ui  ──▶  domain  ◀──  data
         ▲
        core  (shared primitives; depended on by all)
```

- **domain** is pure Kotlin: models, repository *interfaces*, use cases. It
  imports nothing from `data` or `ui`, and no Android framework types.
- **data** implements `domain` interfaces. It owns Retrofit, Room, DTOs,
  entities, and mappers. Nothing outside `data` sees these types.
- **ui** depends on `domain` (models + use cases) only. It never imports `data`.
- **core** holds cross-cutting primitives (`Resource`, `AppError`,
  `DispatcherProvider`, `NetworkMonitor`, DI qualifiers).

Because these boundaries already hold, splitting into Gradle modules is
mechanical.

## Path to multi-module

| Package today | Future module |
| --- | --- |
| `core/*` | `:core:common`, `:core:network` |
| `domain/*` | `:domain` (Kotlin/JVM library) |
| `data/*` | `:data` |
| `ui/components`, `ui/theme` | `:core:ui` |
| `ui/home`, `ui/search`, `ui/details`, `ui/favorites` | `:feature:*` |
| root app | `:app` (DI aggregation + navigation host) |

Steps: extract `:domain` first (no Android deps), then `:data`, then feature
modules. Hilt already aggregates via `SingletonComponent`, so only the
`@InstallIn` modules move with their layer.

## Key design decisions

### Single source of truth
Repositories expose Room-observing flows and treat the network as a refresh
mechanism. This keeps the UI reactive and correct offline. See
`DiseaseRepositoryImpl.refresh()` for the stale-while-revalidate implementation
using `channelFlow` — DB rows stream continuously while a one-shot refresh runs
alongside, surfacing an error only when the cache is empty.

### Provider selection at the composition root
`ProviderModule` is the only place that knows which concrete provider is active.
Swapping data sources, or degrading to `MockProvider` when a key is absent, is a
binding decision — not a code change elsewhere.

### Error taxonomy
Low-level exceptions are mapped to `AppError` (`Network`, `Timeout`, `Http`,
`Unauthorized`, `NotFound`, `Unknown`) in `ErrorMapper`, so the UI renders
meaningful messages without knowing about OkHttp/Retrofit.

### Testability
`DispatcherProvider` is injected everywhere async work happens, so tests use a
single `StandardTestDispatcher`. Use cases and repositories depend on interfaces,
making them trivial to fake with MockK.
