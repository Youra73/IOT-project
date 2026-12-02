import Actor.{ForceActor, HearbeatActor, TempActor, RoastActor}
import Network.Communication
import Sensor.SensorStream
import akka.actor.{ActorSystem, Props}
import Sensor.message_by_object.{Force, HeartBeat, Temperature}

import java.util.concurrent.Executors
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

/**
 * Slides interéssante
 *  message by object : 246
 *  observable :
 *    publish and subscribe : 212
 * */

object Main {
  def main(args: Array[String]): Unit = {
    val system     = ActorSystem("PianoSystem")
    val roastActor = system.actorOf(Props[RoastActor], "roastActor")
    val forceActor = system.actorOf(Props(new ForceActor(roastActor)), "forceActor")
    val tempActor  = system.actorOf(Props(new TempActor(roastActor)), "tempActor")
    val heartActor = system.actorOf(Props(new HearbeatActor(roastActor)), "heartActor")

    val stream = new SensorStream(forceActor, tempActor, heartActor)


    println(
      "\nAll actors created: " +
      s"\n - system : $system" +
      s"\n - forceActor : $forceActor" +
      s"\n - tempActor : $tempActor" +
      s"\n - heartActor : $heartActor" +
      s"\n - roastActor : $roastActor"+
      "\n")

//    implicit val ioEc: ExecutionContext =
//      ExecutionContext.fromExecutor(Executors.newCachedThreadPool())
//
//    val listening: Future[Unit] = Future {
//      Communication.listen(6000, stream)
//    }
//
//    listening.onComplete {
//      case Success(_)  => println("The listening is finished")
//      case Failure(ex) => println(s"Issue with the listening : ${ex.getMessage}")
//    }

    // Thread température
    val temperatureThread = new Thread(() => {
      val temperatures = List(23, 24, 26, 28, 30, 32, 29, 25)
      temperatures.foreach { temp =>
        stream.push(Temperature(temp))
        Thread.sleep(3000)
      }
    })

    // Thread heartbeat
    val heartbeatThread = new Thread(() => {
      val heartbeats = List(75, 80, 95, 110, 125, 100, 85, 75)
      heartbeats.foreach { bpm =>
        stream.push(HeartBeat(bpm))
        Thread.sleep(2000)
      }
    })

    temperatureThread.start()
    heartbeatThread.start()


    for (_ <- 1 to 2) {
      stream.push(Force(450.0, "sol"))
      Thread.sleep(600)
      stream.push(Force(500.0, "sol"))
      Thread.sleep(600)
      stream.push(Force(400.0, "la"))
      Thread.sleep(600)
      stream.push(Force(650.0, "mib"))
      Thread.sleep(600)
      stream.push(Force(700.0, "sib"))
      Thread.sleep(600)
      stream.push(Force(550.0, "sol"))
      Thread.sleep(600)
      stream.push(Force(800.0, "mib"))
      Thread.sleep(600)
      stream.push(Force(500.0, "do"))
      Thread.sleep(600)
      stream.push(Force(600.0, "sol"))
      Thread.sleep(600)
    }

    temperatureThread.join()
    heartbeatThread.join()

    println("fin du concert, attente de 20 secondes")
    Thread.sleep(20000)
    system.terminate()


  }
}
