package com.colofabrix.scala.declinio

import cats.data.ReaderT
import cats.effect.*
import cats.effect.std.Console
import cats.implicits.given
import cats.~>
import com.monovore.decline.*

/**
 * Decline application for any effect F[_] and configuration A that uses a ReaderT to pass the configuration
 */
transparent trait DeclineReaderApp[F[_], A] extends IOApp {

  /**
   * Name of the application
   */
  def name: String

  /**
   * Short description of the application
   */
  def header: String

  /**
   * Version of the application
   */
  def version: String = ""

  /**
   * If set to true, displays a help message when the user inputs wrong arguments
   */
  def helpFlag: Boolean = true

  /**
   * Decline command line options
   */
  def options: Opts[A]

  /**
   * Application main method that uses a ReaderT to pass the compiled configuration
   */
  def runWithReader: ReaderT[F, A, ExitCode]

  /**
   * Executor that transforms the application effect `F[_]` into `IO[_]` required by cats' IOApp
   */
  protected def runEffectToIO: F ~> IO

  /**
   * Exit code used when the help message is printed. Defaults to an error only when arguments could not be parsed.
   */
  protected def helpExitCode(help: Help): ExitCode =
    if help.errors.nonEmpty then
      ExitCode.Error
    else
      ExitCode.Success

  /**
   * Exit code used when the version is printed
   */
  protected def versionExitCode: ExitCode =
    ExitCode.Success

  /**
   * Long name of the version flag
   */
  protected def versionFlagName: String =
    "version"

  /**
   * Short name of the version flag, or an empty string for no short flag
   */
  protected def versionFlagShort: String =
    "v"

  private def runDeclineApp(args: List[String]): IO[ExitCode] =
    val mainOpts        = options.map { config => runEffectToIO(runWithReader.run(config)) }
    val mainVersionOpts = addVersionFlag(mainOpts)
    val mainCommand     = Command(name, header, helpFlag)(mainVersionOpts)
    val feedArgs        = PlatformApp.ambientArgs.getOrElse(args)
    val feedEnv         = PlatformApp.ambientEnvs.getOrElse(sys.env)

    for
      parseResult <- IO.delay(mainCommand.parse(feedArgs, feedEnv))
      exitCode    <- parseResult.fold(printHelp, identity)
    yield exitCode

  final override def run(args: List[String]): IO[ExitCode] =
    runDeclineApp(args)

  private def printHelp(help: Help): IO[ExitCode] =
    val print =
      if help.errors.isEmpty then
        Console[IO].println(help)
      else
        Console[IO].errorln(help)

    print.as(helpExitCode(help))

  private def addVersionFlag(opts: Opts[IO[ExitCode]]): Opts[IO[ExitCode]] =
    Option(version)
      .filter(_.nonEmpty)
      .map { nonNullVersion =>
        Opts
          .flag(versionFlagName, "Print the version number and exit.", versionFlagShort, Visibility.Partial)
          .as(Console[IO].println(nonNullVersion).as(versionExitCode))
          .orElse(opts)
      }
      .getOrElse(opts)

}
