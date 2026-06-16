# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/), and this project adheres
to [Semantic Versioning](https://semver.org/).

## [2.0.0]

### Changed

- **BREAKING:** Compile with Scala 3.3.7 LTS (previously 3.7.4) — improves compatibility with all Scala 3.3.x+ consumers
- `cats-effect` dependency updated to 3.7.0 (previously 3.5.4)
- `cats-core` dependency now explicitly declared (previously undeclared transitive dependency)
- `decline` dependency updated to 2.5.0 (previously 2.4.1)

### Removed

- `cats-effect-kernel` dependency (unused — transitively provided by `cats-effect`)

## [1.0.0] - 2025-01-01

### Added

- `DeclineReaderApp` base trait for building command-line applications with any effect type and `ReaderT` configuration passing
- `DeclineApp` trait providing a simplified `runWithConfig` interface for any effect type
- `IODeclineApp` convenience trait for Cats Effect `IO` applications with direct configuration passing
- `IODeclineReaderApp` convenience trait for Cats Effect `IO` applications using `ReaderT`
- `IOUnitDeclineApp` convenience trait for applications that require no command-line arguments
- Automatic `--help` flag support with configurable behavior via `helpFlag`
- Automatic `--version` flag support when `version` is overridden
- Custom effect type support via natural transformation (`F ~> IO`)
- All dependencies declared with `Provided` scope for consumer version control

[2.0.0]: https://github.com/ColOfAbRiX/declinio/compare/2.0.0
[1.0.0]: https://github.com/ColOfAbRiX/declinio/releases/tag/1.0.0
