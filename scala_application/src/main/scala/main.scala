import Actor.{ForceActor, HearbeatActor, RoastActor, TempActor}
import Network.UDPServer
import Sensor.{SensorParser, SensorStream}
import akka.actor.{ActorSystem, Props}
import rx.lang.scala.subjects.PublishSubject

import scala.concurrent.ExecutionContext.Implicits.global
import Network.API.HttpAPI
import Sensor.message_by_object.Force

import java.util.concurrent.Executors
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

object Main {
  def main(args: Array[String]): Unit = {
    val system     = ActorSystem("PianoSystem")
    val roasts     = PublishSubject[String]()
    val roastActor = system.actorOf(Props(new RoastActor(roasts)), "roastActor")
    val forceActor = system.actorOf(Props(new ForceActor(roastActor)), "forceActor")
    val tempActor  = system.actorOf(Props(new TempActor(roastActor)), "tempActor")
    val heartActor = system.actorOf(Props(new HearbeatActor(roastActor)), "heartActor")

  

    val stream = new SensorStream(forceActor, tempActor, heartActor)

    val udpServer = new UDPServer(5000, message => {
        SensorParser.parse(message) match {
      case Success(reading) =>
        println("--------------------")
        println(s"Parsed: $reading")
        stream.push(reading)

      case Failure(exception) =>
        println(s"Parsing error: ${exception.getMessage}")
    }
    })

    udpServer.start()
    println(
      "\nAll actors created: " +
      s"\n - system : $system" +
      s"\n - forceActor : $forceActor" +
      s"\n - tempActor : $tempActor" +
      s"\n - heartActor : $heartActor" +
      s"\n - roastActor : $roastActor"+
      "\n")

    


    new HttpAPI(stream, roasts)(system).start(8080).onComplete {
      case Success(binding) => println(s"HTTP server online on ${binding.localAddress}")
      case Failure(ex)      => println(s"HTTP server failed to start : ${ex.getMessage}")
    }

    scala.io.StdIn.readLine()
    udpServer.stop()
    system.terminate()


  }
}