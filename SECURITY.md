# Nyxastrix Security Policy

## Supported versions

No release tags or formal supported-version table is present. The app module declares `versionName = "1.0.1"` and `versionCode = 1`. Security reports should target the latest source on the default branch unless maintainers specify otherwise.

## Reporting vulnerabilities

Do not open a public issue containing secrets or an exploitable reproduction. Report privately to the repository owner:

- GitHub: https://github.com/TheOrionGD
- Project: https://github.com/TheOrionGD/Nyxastrix

If private reporting is unavailable, use the public project issue tracker only for non-sensitive coordination and include no secrets or exploit details.

## Security architecture

- Native Android application with local-only player and campaign data
- Room SQLite database named `nyxastrix_game_db`
- DataStore preferences for settings and progression
- No remote authentication, authorization, or application server
- No account or role permissions
- Android INTERNET, VIBRATE, and POST_NOTIFICATIONS permissions

## Implemented controls

- Release signing variables are externalized in Gradle
- `.env.example` contains placeholders only
- Blank profile fields fall back to existing values
- DataStore IO read exceptions are caught and emit empty preferences
- Android backup/data-extraction XML files are present

## Secret management

`KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` are read from process environment variables. Never commit keystores or passwords.

## Dependency and configuration considerations

Dependency versions are centralized in `gradle/libs.versions.toml`. The repository does not commit dependency vulnerability scanning or CI checks.

## Known limitations

- Room migrations use destructive fallback
- No remote authentication or authorization exists
- No verified analytics/crash-reporting backend exists
- No formal security test suite or penetration test is committed
- Retrofit/OkHttp/Moshi dependencies do not create an implemented remote API
- Notification and backup behavior is not operationally verified

Related: [Database schema](DATABASE_SCHEMA.md) · [Environment template](.env.example) · [Architecture](ARCHITECTURE.md).
