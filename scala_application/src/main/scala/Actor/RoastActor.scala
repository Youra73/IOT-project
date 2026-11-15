package Actor

import Sensor.message_by_object.{Temperature, TempFormat}
import Sensor.message_by_object.Force
import akka.actor._

/**
 * Create the thread for the Roast actor
 * */
class RoastActor extends Actor{
  override def receive: Receive = {
    case TempFormat(value, level) =>
      treatData(value, level)
  }


  def treatData(value:Double, level : String): Unit = {
    println(s"Temperature received: $value, $level")
  }

}
