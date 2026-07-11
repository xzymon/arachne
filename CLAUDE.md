# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Arachne is a Spring Boot web spider that scrapes financial news from stooq.pl. It uses Selenium/ChromeDriver to render JavaScript-heavy pages and Jsoup to parse HTML. Scraped article metadata is stored in PostgreSQL; raw HTML can optionally be saved to the filesystem.

## Build & Run Commands

```bash
# Build
./gradlew build

# Run tests only
./gradlew test

# Run a single test class
./gradlew test --tests "com.xzymon.arachne.ArachneApplicationTests"

# Run the app (requires PostgreSQL)
./gradlew bootRun

# Build WAR for deployment
./gradlew war
```

## Database Setup

PostgreSQL is required. Start a local dev container with:

```bash
bash scripts/docker/postgres-run-devel.bash
```

This starts `postgres:17.2-alpine3.20` on port 5432 with credentials `arachne/arachne`, database `arachne`, and a named volume `arachne-data-devel`. Schema migrations run automatically via Liquibase on startup (`classpath:/db/changelog/db.changelog-master.xml`).

For the test profile: `scripts/docker/postgres-run-test.bash`

## Spring Profiles

The app uses Spring profiles to switch between scraping backends:

- **`prod`** — activates `SeleniumScrapingService`: launches headless ChromeDriver, sets stooq.pl session cookies, and fetches live pages.
- **`test`** — activates `FileScrapingService`: serves pre-saved HTML files from disk (no browser required). File mappings are hardcoded in the service — update `pageNumberToListPageFileNamePartMap` and `fullUrlToArticleFileNamePartMap` when adding new test fixtures.

Run with a profile: `./gradlew bootRun --args='--spring.profiles.active=prod'`

## Architecture

**Scraping flow (entry point: `ScheduledTask` — fires every minute):**

1. Reads `scrapping_runtime_flags` table (single row, id=1) to check which modes are active.
2. If `requests_processing_active`: picks up `StqScrapRequest` rows with status `NEW` and calls `ScrapingManagementService.enterScrapingArticlesListPagesWithConstraints()` — walks paginated article list pages until `untilUrl` is matched or all pages are exhausted.
3. If `articles_processing_active`: picks up up to 30 `ListEntry` rows with status `NEW` and calls `ScrapingManagementService.scrapeAndSaveArticle()` for each.

**Two-phase scraping:**
- Phase 1 (list): scrapes paginated article indexes → populates `list_entry` table with URL, title, date, provider, category (status=`NEW`).
- Phase 2 (articles): fetches each article URL → updates `list_entry` with full content and extended date (status=`DOWNLOADED`).

A random 0–10 second delay is inserted between requests to avoid rate limiting (`ScrapingManagementService.waitToCheatServer()`).

**Key classes:**
- `ScrapingService` (interface) — `scrapeArticlesListPageDoc(int page)` and `scrapeArticleDoc(String url)`, returning a Jsoup `Document`.
- `ExtractDataService` — parses Jsoup Documents using XPath selectors configured in `application.properties` (`count.xpath`, `list.xpath`, `article.xpath`).
- `ScrappingRuntimeFlagsController` (`PATCH /api/v1/admin/runtime-flags`) — toggles `requestsProcessingActive`/`articlesProcessingActive` at runtime without restart.
- `StqScrapEntryPointController` (`GET /api/v1/stq-scrap/start`, `/startUntil`) — registers a new `StqScrapRequest` for the scheduler to pick up.

**Enhancement phase (post-scraping cleanup, triggered manually):**

After a `ListEntry` reaches `DOWNLOADED`, it can be run through an `Enhancer` to normalize/derive fields before being considered done. This is a separate, manually-triggered step — it does not run on the `ScheduledTask` cron.

- `Enhancer` (interface) — `getName()` + `enhance(ListEntry entry)`.
- `ListEntryEnhancer` (name `"listEntry"`) — the only implementation currently. Parses `dateString` (Polish weekday/month abbreviations, e.g. `"wto, 10 gru 2024, 10:57"`) into `extractedDate`, strips the `"- "` prefix from `category`, and sets `contentLength` from `content`.
- `ListEntryEnhancingManagementService.runEnhancer(Enhancer, maxId)` — loads all `DOWNLOADED` entries with `id <= maxId`, runs the enhancer on each, and sets status to `ENHANCED` on success or `ENHANCE_ERROR` on failure (per-entry, so one bad entry doesn't abort the batch).
- `EnhancerController` (`GET /v1/enhance/{name}?maxId=`) — looks up the named enhancer and triggers `runEnhancer` for it.

`ListEntryStatus` values: `NEW` → `DOWNLOADED` → `ENHANCED` (or `ENHANCE_ERROR`), plus `ERROR` for scraping failures.

## ChromeDriver Configuration

`SeleniumScrapingService` resolves ChromeDriver in this priority order:
1. `webdriver.chrome.driver.path` property (e.g., `/usr/bin/chromedriver` for Arch Linux) — skips WebDriverManager entirely.
2. `wdm.forcedDriverVersion` — downloads a specific version via WebDriverManager.
3. Auto-detection via WebDriverManager (downloads latest, caches in `~/.cache/selenium/`).

On Arch Linux, use option 1: the `chromedriver` package tracks `chromium` exactly.

## Filesystem Storage

Raw HTML can be saved for offline re-processing. Paths are configured per profile:
- `scraping.storage.stq.html.list` — article list pages
- `scraping.storage.stq.html.article` — individual articles
- `filesystem.save.list` / `filesystem.save.article` — boolean flags controlling whether saving is active

Prod default: `~/Downloads/stooq/arachne/{list,article}`. Test default: saving disabled.

## Dependency Versions

Managed in `gradle.properties`: `selenium_java_version`, `webdrivermanager_version`, `jsoup_version`, `mapstruct_version`. MapStruct generates `DefaultMapperImpl` at compile time via annotation processor.
