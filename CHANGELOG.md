# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/), and this project adheres
to [Semantic Versioning](https://semver.org/).

## [2.1.0] - 16/12/2026

### Added

- `helpExitCode` hook for the exit code when help is printed (default: `Error` on parse errors, `Success` on `--help`)
- `versionExitCode` hook for the exit code when the version is printed (default: `Success`)

### Changed

- Build upgraded to sbt 2.1.3 and Scala 3.3.9
- Updated dependency cats-effect to 3.7.1
- Updated dependency decline to 2.6.2
- Replaced `sbt-scalafmt` with `sbt-dixtra` for formatting
- Removed `sbt-explicit-dependencies` (no sbt 2 release)

## [2.0.0] - 20/06/2026

### Changed

- **BREAKING:** Scala version changed to 3.3.7 LTS for broader binary compatibility
- Updated dependency cats-effect to 3.7.0
- Updated dependency decline to 2.5.0
- `cats-core` dependency now explicitly declared (previously undeclared transitive dependency)

### Removed

- `cats-effect-kernel` dependency (unused — transitively provided by `cats-effect`)

## [1.0.0] - 2025-01-01

### Added

- `DeclineReaderApp` base trait for command-line apps with any effect type and `ReaderT` configuration passing
- `DeclineApp` trait providing a simplified `runWithConfig` interface for any effect type
- `IODeclineApp` convenience trait for Cats Effect `IO` applications with direct configuration passing
- `IODeclineReaderApp` convenience trait for Cats Effect `IO` applications using `ReaderT`
- `IOUnitDeclineApp` convenience trait for applications that require no command-line arguments
- Automatic `--help` flag support with configurable behavior via `helpFlag`
- Automatic `--version` flag support when `version` is overridden
- Custom effect type support via natural transformation (`F ~> IO`)
- All dependencies declared with `Provided` scope for consumer version control

[2.1.0]: https://github.com/ColOfAbRiX/declinio/releases/tag/2.1.0
[2.0.0]: https://github.com/ColOfAbRiX/declinio/releases/tag/2.0.0
[1.0.0]: https://github.com/ColOfAbRiX/declinio/releases/tag/1.0.0
