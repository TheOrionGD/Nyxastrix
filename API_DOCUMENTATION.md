# Nyxastrix API Documentation

## API overview

Nyxastrix does not currently implement an HTTP API, backend server, web API, or external application integration. It is a native Android app whose data is local.

Related: [Architecture](ARCHITECTURE.md) · [Technology stack](TECH_STACK.md) · [Database schema](DATABASE_SCHEMA.md).

## Base URL and version

No base URL or API version is implemented. Retrofit 2.12.0, OkHttp 4.10.0, and Moshi 1.15.2 are declared dependencies, but the repository contains no Retrofit service interface or configured endpoint.

## Authentication

No API authentication, bearer token, API key, or OAuth flow is implemented.

## HTTP endpoints

No HTTP endpoint methods or paths are implemented. The repository therefore has no verified request/response contract.

## Headers and parameters

No application HTTP headers, path parameters, query parameters, or request bodies are implemented.

## Response and error structures

No HTTP status codes or API error response formats exist. Puzzle and repository errors are represented in Kotlin state/results rather than HTTP responses.

## Webhooks

No webhooks are implemented.

## External integrations

| Integration | Operational status |
|---|---|
| Android lifecycle | Implemented locally |
| Android notifications | Implemented locally |
| Haptics/audio | Implemented locally |
| Remote AI | Not implemented |
| Analytics service | Not implemented |
| REST API | Not implemented |

## Internal application operations

The available internal operations are repository and engine methods. Examples include:

- `GameRepository.recordMissionResult(...)`
- `GameRepository.discoverEvidence(...)`
- `GameRepository.toggleEquipItem(...)`
- `GameRepository.unlockSkill(...)`
- `PuzzleEngine.validatePacketRoute(...)`
- `TacticalGridPuzzleEngine` action methods

These are Kotlin APIs, not network endpoints. Their data behavior is documented in [DATABASE_SCHEMA.md](DATABASE_SCHEMA.md).
