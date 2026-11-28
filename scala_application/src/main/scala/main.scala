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


//    stream.push(Force(900.0,   "sol"))
//    stream.push(Force(250.0,  "sol"))
//    stream.push(Force(500.0,  "sol"))
//    stream.push(Force(900.0,  "fa"))
//    stream.push(Force(300.0,  "re"))
//    stream.push(Force(900.0,  "mib"))
//    stream.push(Force(900.0,  "sib"))
//    stream.push(Force(300.0,  "sol"))
//    stream.push(Force(300.0,  "sol"))
//    stream.push(Force(300.0,  "mi"))
//    stream.push(Force(300.0,  "sol"))
//    stream.push(Force(300.0,  "fa"))
      stream.push(HeartBeat(60))
      stream.push(HeartBeat(160))
//    stream.push(Temperature(40.0))
//    stream.push(Temperature(6.0))

    Thread.sleep(30000)
    system.terminate()


  }
}
