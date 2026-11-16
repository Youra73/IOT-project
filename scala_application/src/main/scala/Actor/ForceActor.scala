package Actor

import Sensor.message_by_object.Force
import akka.actor._

/**
 * Create the thread for the force actor
 * */
class ForceActor(actorRoast : ActorRef)extends Actor{
  override def receive: Receive = {
    case Force(value, note) =>
      treatData(value, note)
  }


  def treatData(value:Double, note:String): Unit = {
    println(s"Force receive by force sensor: $value and $note")
  }

}
