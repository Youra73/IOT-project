import Actor.{ForceActor, HearbeatActor, RoastActor, TempActor}
import DataBase.Gif.GifStore
import Network.Communication
import Sensor.SensorStream
import akka.actor.{ActorSystem, Props}
import rx.lang.scala.subjects.PublishSubject
import scala.concurrent.ExecutionContext.Implicits.global
import Network.API.HttpAPI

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
    val roasts     = PublishSubject[String]()
    val roastActor = system.actorOf(Props(new RoastActor(roasts)), "roastActor")
    val forceActor = system.actorOf(Props(new ForceActor(roastActor)), "forceActor")
    val tempActor  = system.actorOf(Props(new TempActor(roastActor)), "tempActor")
    val heartActor = system.actorOf(Props(new HearbeatActor(roastActor)), "heartActor")

    val store = new GifStore
    store.insert("P_H", "cryingCat.gif")
    println(store.random("P_H"))
    println(store.random("valeur éronnée"))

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

/*
    stream.push(Force(400.0,   "la"))
    Thread.sleep(300)
    stream.push(Force(900.0,   "si"))
    Thread.sleep(300)
    stream.push(Force(900.0,   "sol"))
    Thread.sleep(300)
    stream.push(Force(900.0,   "mib"))
    Thread.sleep(300)
    stream.push(Force(900.0,   "sib"))
    Thread.sleep(300)
    stream.push(Force(900.0,   "la"))

 */

    new HttpAPI(stream, roasts)(system).start(8080).onComplete {
      case Success(binding) => println(s"HTTP server online on ${binding.localAddress}")
      case Failure(ex)      => println(s"HTTP server failed to start : ${ex.getMessage}")
    }

    scala.io.StdIn.readLine()
    system.terminate()


  }
}
