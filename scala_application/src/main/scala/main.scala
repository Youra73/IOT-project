import Actor.{ForceActor, HeartbeatActor, RoastActor, TempActor, SessionActor}
import Network.UDPServer
import Sensor.{SensorParser, SensorStream}
import akka.actor.{ActorSystem, Props}
import rx.lang.scala.subjects.PublishSubject
import Network.API.HttpAPI
import Sensor.message_by_object.{Force, HeartBeat, StartSession, StopSession, Temperature}
import ujson.Obj

import java.util.concurrent.Executors
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}
import scala.io.StdIn

/**
 * Slides interéssante
 *  message by object : 246
 *  observable :
 *    publish and subscribe : 212
 * */

object Main {
  def main(args: Array[String]): Unit = {
    implicit val system = ActorSystem("PianoSystem")
    import system.dispatcher
    val roasts     = PublishSubject[ujson.Obj]()
    val roastActor = system.actorOf(Props(new RoastActor(roasts)), "roastActor")
    val forceActor = system.actorOf(Props(new ForceActor(roastActor)), "forceActor")
    val tempActor  = system.actorOf(Props(new TempActor(roastActor)), "tempActor")
    val heartActor = system.actorOf(Props(new HeartbeatActor(roastActor)), "heartActor")
    val sessionActor = system.actorOf(Props(new SessionActor(forceActor, tempActor, heartActor)), "sessionActor")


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

    new HttpAPI(stream, roasts,
      onStart = () => { sessionActor ! StartSession; roastActor ! StartSession
        stream.push(Temperature(36))
        stream.push(HeartBeat(70))
        stream.push(Temperature(36))
        stream.push(Force(900, "Si_b"))
        stream.push(Force(900, "Mi_b"))
        stream.push(Force(900, "Mi_b"))
        stream.push(Force(900, "Mi_b"))
        stream.push(HeartBeat(160))
        stream.push(Force(900, "Mi_b"))
        stream.push(Force(900, "Mi_b"))
        stream.push(Temperature(10))
        stream.push(Force(900, "Mi_b"))
        stream.push(Force(900, "Mi_b"))
      }, // the counter is in the RoastActor now
      onStop  = () => sessionActor ! StopSession
      ).start(8080).onComplete {
        case Success(binding) => {
          println(s"HTTP server started on ${binding.localAddress}")
        }
        case Failure(ex)      => println(s"Unable to start the HTTP server : ${ex.getMessage}")
      }


    println("Press Enter to stop.")
    StdIn.readLine()
    udpServer.stop()
    system.terminate()


  }
}