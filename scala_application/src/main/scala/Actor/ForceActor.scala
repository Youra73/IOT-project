package Actor

import Sensor.message_by_object.Force
import akka.actor._

/**
 * Create the thread for the force actor
 * */
class ForceActor extends Actor{
  override def receive: Receive = {
    case Force(value) =>
      treatData(value)
  }


  def treatData(value:Double): Unit = {
    println(s"Force receive by force sensor: $value")
  }

}
