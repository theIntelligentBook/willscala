enablePlugins(ScalaJSPlugin)

name := "Will Scala"

// Scala 3.9 is the current Long Term Support release line
scalaVersion := "3.9.0"

// This is an application with a main method
scalaJSUseMainModuleInitializer := true

// Because we then use webpack to build the final output
// Note, we use the CommonJSModule output, as otherwise Scala.js will skip using the Closure compiler to
// shrink the full output.
scalaJSLinkerConfig ~= { _.withModuleKind(ModuleKind.CommonJSModule) }

// Needed while we depend on a -SNAPSHOT version of Veautiful
resolvers += Resolver.sonatypeCentralSnapshots

// For Lava Maze and Amdram
resolvers += "jitpack" at "https://jitpack.io"

val veautifulVersion = "0.4.0-SNAPSHOT"

libraryDependencies ++= Seq(
  "com.wbillingsley" %% "doctacular" % veautifulVersion,

  // Amdram. Its snapshots were on OSSRH, which has been retired, so this is the same commit from JitPack
  "com.github.wbillingsley.amdram" %% "amdram" % "993bfbd89b",

  // macrotask executor
  "org.scala-js" %% "scala-js-macrotask-executor" % "1.1.1",

  // From JitPack. These only need a single %, as they are top-level projects there. They are pinned to a commit, so
  // that this site only changes version when we choose to.
  "com.github.wbillingsley" % "lavamaze" % "de67885fed"
)

val deployFast = taskKey[Unit]("Copies the fastLinkJS script to deployscripts/")
val deployFull = taskKey[Unit]("Copies the fullLinkJS script to deployscripts/")

// Used by GitHub Actions to get the script out from the .gitignored target directory
// These mustn't be cached (sbt 2 caches tasks by default), or the file might not be copied.
deployFast := Def.uncached {
  val opt = (Compile / fastOptJS).value
  IO.copyFile(opt.data, new java.io.File("target/compiled.js"))
}

deployFull := Def.uncached {
  val opt = (Compile / fullOptJS).value
  IO.copyFile(opt.data, new java.io.File("target/compiled.js"))
}
