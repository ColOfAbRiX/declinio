import org.typelevel.scalacoptions.ScalacOptions

// Project Information

val scala3Version          = "3.3.9"
val catsEffectVersion      = "3.7.1"
val catsCoreVersion        = "2.13.0"
val declineVersion         = "2.6.2"
val munitVersion           = "1.3.6"
val munitCatsEffectVersion = "2.2.1"

// Global Settings

Global / run / fork             := true
Global / onChangedBuildSource   := ReloadOnSourceChanges
Global / tpolecatExcludeOptions ++= Set(ScalacOptions.warnUnusedLocals)
Test / tpolecatScalacOptions    := Set.empty

addCommandAlias(
  "styleApply",
  "; scalafixEnable; scalafixAll; session clear; dixtraFormatAll",
)
addCommandAlias(
  "styleCheck",
  "; scalafixEnable; scalafixAll --check; session clear; dixtraCheckAll",
)

ThisBuild / publishTo := {
  val centralSnapshots = "https://central.sonatype.com/repository/maven-snapshots/"
  if isSnapshot.value then
    Some("central-snapshots" at centralSnapshots)
  else
    localStaging.value
}

lazy val root =
  project
    .in(file("."))
    .settings(
      name          := "declinio",
      version       := "2.1.0",
      description   := "A Cats Effect integration for Decline command-line parser",
      organization  := "com.colofabrix.scala",
      scalaVersion  := scala3Version,
      scalacOptions += "-Wunused:all",
      libraryDependencies ++= Seq(
        "com.monovore"  %% "decline"           % declineVersion         % Provided,
        "org.typelevel" %% "cats-core"         % catsCoreVersion        % Provided,
        "org.typelevel" %% "cats-effect"       % catsEffectVersion      % Provided,
        "org.typelevel" %% "cats-effect-std"   % catsEffectVersion      % Provided,
        "org.scalameta" %% "munit"             % munitVersion           % Test,
        "org.typelevel" %% "munit-cats-effect" % munitCatsEffectVersion % Test,
      ),
      semanticdbEnabled := true,
      semanticdbVersion := scalafixSemanticdb.revision,
    )
    .settings(publishSettings)

// Publishing Settings

lazy val publishSettings =
  Seq(
    homepage             := Some(uri("https://github.com/ColOfAbRiX/declinio")),
    startYear            := Some(2025),
    organizationName     := "ColOfAbRiX",
    organizationHomepage := Some(uri("https://github.com/ColOfAbRiX")),
    licenses             := List(License.MIT),
    scmInfo := Some(
      ScmInfo(
        uri("https://github.com/ColOfAbRiX/declinio"),
        "scm:git@github.com:ColOfAbRiX/declinio.git",
      ),
    ),
    developers := List(
      Developer(
        "ColOfAbRiX",
        "Fabrizio Colonna",
        "colofabrix@tin.it",
        uri("https://github.com/ColOfAbRiX"),
      ),
    ),
    pomIncludeRepository := { _ => false },
    publishMavenStyle    := true,
    versionScheme        := Some("early-semver"),
    // dixtra: off
    // Scaladoc settings
    Compile / doc / scalacOptions ++= Seq(
      "-doc-title", "Declinio API Documentation",
      "-doc-version", version.value,
      "-encoding", "UTF-8",
    ),
    // dixtra: on
    // External API mappings for Scaladoc links (required because we use Provided)
    apiMappings ++= {
      val converter = fileConverter.value
      val cp =
        (Compile / fullClasspath)
          .value
          .map(
            attributed =>
              attributed.data -> converter.toPath(attributed.data).toFile,
          )

      def findJar(nameContains: String) =
        cp.collectFirst { case (ref, file) if file.getName.contains(nameContains) => ref }

      val mappings =
        Map(
          findJar("cats-effect_3")        -> uri("https://typelevel.org/cats-effect/api/3.x/"),
          findJar("cats-effect-kernel_3") -> uri("https://typelevel.org/cats-effect/api/3.x/"),
          findJar("cats-effect-std_3")    -> uri("https://typelevel.org/cats-effect/api/3.x/"),
          findJar("decline_3")            -> uri("https://ben.kirw.in/decline/"),
          findJar("cats-core_3")          -> uri("https://typelevel.org/cats/api/"),
        )

      mappings.collect { case (Some(jar), docUrl) => jar -> docUrl }
    },
  )
