ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.13.16"

lazy val root = (project in file("."))
  .settings(
    name := "scala_application",
    libraryDependencies ++= Seq(
      "io.reactivex"      %% "rxscala"     % "0.27.0",
      "com.typesafe.akka" %% "akka-actor"  % "2.6.21",
      "com.typesafe.akka" %% "akka-stream" % "2.6.21",
      "com.typesafe.akka" %% "akka-http"   % "10.2.10",
      "ch.megard"         %% "akka-http-cors" % "1.1.3",
      "com.lihaoyi"       %% "ujson"       % "3.1.0",
      "org.xerial" % "sqlite-jdbc" % "3.46.1.3"
    )
  )