package com.colofabrix.scala.declinio

import cats.effect.*
import com.monovore.decline.*
import munit.CatsEffectSuite

class DeclineReaderAppSpec extends CatsEffectSuite {

  private trait TestApp extends IODeclineApp[Unit] {
    override def name: String                         = "declinio-test"
    override def header: String                       = "Test application"
    override def options: Opts[Unit]                  = Opts.unit
    override def runWithConfig(c: Unit): IO[ExitCode] = IO.pure(ExitCode.Success)
  }

  private def exitCodeOf(app: IOApp, args: String*): IO[Int] =
    app.run(args.toList).map(_.code)

  private def capture(app: IOApp, args: String*): IO[(String, String)] =
    IO.blocking {
      val out         = new java.io.ByteArrayOutputStream()
      val err         = new java.io.ByteArrayOutputStream()
      val originalOut = System.out
      val originalErr = System.err
      try {
        System.setOut(new java.io.PrintStream(out, true, "UTF-8"))
        System.setErr(new java.io.PrintStream(err, true, "UTF-8"))
        app.run(args.toList).unsafeRunSync()
        (out.toString("UTF-8"), err.toString("UTF-8"))
      } finally {
        System.setOut(originalOut)
        System.setErr(originalErr)
      }
    }

  test("returns Error on parse errors by default") {
    val app = new TestApp {}

    exitCodeOf(app, "--unknown").map(code => assertEquals(code, 1))
  }

  test("returns Success on --help by default") {
    val app = new TestApp {}

    exitCodeOf(app, "--help").map(code => assertEquals(code, 0))
  }

  test("runs the application and returns its exit code on valid arguments") {
    val app =
      new TestApp {
        override def runWithConfig(c: Unit): IO[ExitCode] = IO.pure(ExitCode(7))
      }

    exitCodeOf(app).map(code => assertEquals(code, 7))
  }

  test("prints help to stdout and errors to stderr") {
    val app = new TestApp {}

    for
      help  <- capture(app, "--help")
      error <- capture(app, "--unknown")
    yield
      val (helpOut, helpErr)   = help
      val (errorOut, errorErr) = error
      assert(helpOut.contains("Options and flags:"), s"help output: $helpOut")
      assert(!helpErr.contains("Options and flags:"), s"help error output: $helpErr")
      assert(errorErr.contains("Unexpected option: --unknown"), s"error output: $errorErr")
      assert(!errorOut.contains("Unexpected option"), s"error stdout: $errorOut")
  }

  test("treats --help as a parse error when helpFlag is false") {
    val app =
      new TestApp {
        override def helpFlag: Boolean = false
      }

    exitCodeOf(app, "--help").map(code => assertEquals(code, 1))
  }

  test("uses helpExitCode for parse errors") {
    val app =
      new TestApp {
        override protected def helpExitCode(help: Help): ExitCode =
          if help.errors.nonEmpty then ExitCode(64) else ExitCode(0)
      }

    exitCodeOf(app, "--unknown").map(code => assertEquals(code, 64))
  }

  test("uses helpExitCode for --help") {
    val app =
      new TestApp {
        override protected def helpExitCode(help: Help): ExitCode =
          if help.errors.nonEmpty then ExitCode(64) else ExitCode(0)
      }

    exitCodeOf(app, "--help").map(code => assertEquals(code, 0))
  }

  test("supports --version and -v when version is defined") {
    val app =
      new TestApp {
        override def version: String = "1.2.3"
      }

    for
      long  <- exitCodeOf(app, "--version")
      short <- exitCodeOf(app, "-v")
    yield
      assertEquals((long, short), (0, 0))
  }

  test("treats --version as a parse error when version is empty") {
    val app = new TestApp {}

    exitCodeOf(app, "--version").map(code => assertEquals(code, 1))
  }

  test("uses versionExitCode for --version") {
    val app =
      new TestApp {
        override def version: String                     = "1.2.3"
        override protected def versionExitCode: ExitCode = ExitCode(42)
      }

    exitCodeOf(app, "--version").map(code => assertEquals(code, 42))
  }

  test("allows customizing the version flag names to avoid -v collisions") {
    val app =
      new TestApp {
        override def version: String                      = "1.2.3"
        override protected def versionFlagName: String    = "ver"
        override protected def versionFlagShort: String   = ""
        override def options: Opts[Unit]                  = Opts.flag("verbose", "Verbose", "v").orFalse.map(_ => ())
        override def runWithConfig(c: Unit): IO[ExitCode] = IO.pure(ExitCode(7))
      }

    for
      verbose <- exitCodeOf(app, "-v")
      ver     <- exitCodeOf(app, "--ver")
      version <- exitCodeOf(app, "--version")
    yield
      assertEquals(verbose, 7)
      assertEquals(ver, 0)
      assertEquals(version, 1)
  }

}
