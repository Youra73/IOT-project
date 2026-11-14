import Actor.{ForceActor, HearbeatActor, TempActor}
import Sensor.SensorStream
import akka.actor.{ActorSystem, Props}
import Sensor.message_by_object.{Force, HeartBeat, Temperature}

/**
 * Slides interéssante
 *  message by object : 246
 *  observable :
 *    publish and subscribe : 212
 * */

object Main {
  def main(args: Array[String]): Unit = {
    val system     = ActorSystem("PianoSystem")
    val forceActor = system.actorOf(Props[ForceActor], "forceActor")
    val tempActor  = system.actorOf(Props[TempActor], "tempActor")
    val heartActor = system.actorOf(Props[HearbeatActor], "heartActor")

    val stream = new SensorStream(forceActor, tempActor, heartActor)

    stream.push(Force(7.3, "ré"))
    stream.push(HeartBeat(72))
    stream.push(Temperature(36.6))

    Thread.sleep(2000)
    system.terminate()
  }
}
