# MediScope AI - Technical Specification

## Vision

MediScope AI is a production-quality Android application built to
demonstrate Senior/Staff Android engineering skills. The app enables
users to browse diseases, search medical conditions, read symptoms,
causes, treatments, prevention, risk factors, related medications, view
educational videos and medical images, generate AI summaries, and save
favorites for offline access.

> **Medical Disclaimer:** All information is for educational purposes
> only and is **not** medical advice.

------------------------------------------------------------------------

# Goals

-   Modern Android application using Kotlin and Jetpack Compose
-   Clean Architecture + MVVM
-   Provider-agnostic API layer
-   Offline-first using Room
-   Dependency Injection with Hilt
-   Highly testable and modular
-   Production-ready code quality

------------------------------------------------------------------------

# Technology Stack

-   Kotlin
-   Jetpack Compose
-   Material 3
-   Clean Architecture
-   MVVM
-   Repository Pattern
-   Hilt
-   Room
-   Retrofit
-   OkHttp
-   Coroutines
-   Flow / StateFlow
-   Navigation Compose
-   Coil
-   DataStore
-   WorkManager
-   Kotlin Serialization (or Moshi)
-   JUnit5
-   MockK
-   Turbine
-   Compose UI Testing

Minimum SDK: 26

------------------------------------------------------------------------

# Architecture

    UI (Compose)
        ↓
    ViewModel
        ↓
    Use Cases
        ↓
    Repository (Interface)
        ↓
    Repository Implementation
        ↓
    +----------------------------+
    | Remote Data Source         |
    | Local Data Source (Room)   |
    +----------------------------+

Business logic must never depend on concrete API implementations.

------------------------------------------------------------------------

# API Provider Abstraction

Every external provider must implement a common contract.

    HealthContentProvider
        ├── ApiNinjasDiseaseProvider
        ├── OpenFDAProvider
        ├── WHOProvider
        ├── NIHProvider
        └── MockProvider

The active provider must be selected via Hilt bindings only.

Replacing API Ninjas should not require changes to ViewModels, UseCases,
or Repositories.

------------------------------------------------------------------------

# Primary API

API Ninjas Disease API

Features: - Disease name - Symptoms - Causes - Treatments - Prevention -
Risk factors - Description

------------------------------------------------------------------------

# Secondary APIs

## YouTube Data API

-   Educational videos
-   Doctor talks
-   Treatment videos

## OpenAI API (Future)

-   AI summaries
-   Simple explanations
-   Research summaries

Medical image providers should be abstracted for future replacement.

------------------------------------------------------------------------

# Features

## Home

-   Popular diseases
-   Categories
-   Search
-   Favorites
-   Recently viewed

## Search

-   Partial search
-   Suggestions
-   Recent history
-   Offline search

## Disease Details

-   Overview
-   Symptoms
-   Causes
-   Treatments
-   Prevention
-   Risk factors
-   Complications
-   Related medications
-   Medical images
-   Educational videos
-   AI summary
-   Favorite
-   Share

## Favorites

-   Offline
-   Room persistence

------------------------------------------------------------------------

# Offline Strategy

Repository flow:

1.  Read cache.
2.  If cache valid → return.
3.  Else fetch remote.
4.  Save Room.
5.  Return fresh data.
6.  On network failure return cached data if available.

------------------------------------------------------------------------

# Room Entities

-   DiseaseEntity
-   FavoriteEntity
-   RecentSearchEntity
-   CachedVideoEntity
-   CachedImageEntity
-   CacheMetadataEntity

------------------------------------------------------------------------

# UI

Material 3

Reusable components: - DiseaseCard - SearchBar - SymptomChip -
TreatmentCard - VideoCard - ImageCarousel - FavoriteButton -
LoadingView - ErrorView - EmptyView

Support: - Dark Mode - Tablets - Foldables - Accessibility - Dynamic
Colors

------------------------------------------------------------------------

# Hilt Modules

-   NetworkModule
-   DatabaseModule
-   RepositoryModule
-   ProviderModule
-   DispatcherModule

------------------------------------------------------------------------

# Testing

Unit Tests - Repository - Use Cases - ViewModels - API Provider -
Database

UI Tests - Compose

Integration Tests - Fake providers - Mock repositories

------------------------------------------------------------------------

# Extensibility

Future providers: - OpenFDA - WHO - NIH - PubMed - ClinicalTrials.gov -
FHIR services

Only implement the provider interface and update the Hilt binding.

------------------------------------------------------------------------

# Deliverables

Generate a complete Android Studio project including: - Clean
Architecture - MVVM - Room - Hilt - Retrofit - Provider abstraction -
Offline caching - Search - Favorites - Educational videos - AI
summaries - Tests - Documentation

The codebase should be modular, scalable, production-ready, and suitable
for showcasing Senior Android engineering skills.
