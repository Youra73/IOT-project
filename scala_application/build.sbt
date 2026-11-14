ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.13.16"

lazy val root = (project in file("."))
  .settings(
    name := "scala_application",
    libraryDependencies ++= Seq(
      "io.reactivex" %% "rxscala" % "0.27.0",
      "com.typesafe.akka" %% "akka-actor" % "2.6.21",
      "com.lihaoyi" %% "ujson" % "3.1.0"
    )
  )