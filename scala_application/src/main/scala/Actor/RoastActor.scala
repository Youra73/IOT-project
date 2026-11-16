package Actor

import Data.EnumTemp
import Sensor.message_by_object.{Force, ForceFormat, HeartbeatFormat, TempFormat, Temperature}
import akka.actor._


/**
 * Create the thread for the Roast actor
 * */
class RoastActor extends Actor{
  override def receive: Receive = {
    case TempFormat(value, level) => print()
    case HeartbeatFormat(value, level) => print()
    case ForceFormat(value,note, level) => print()
  }


  def treatData(value:Double, level: Enumeration): Unit = {
    println(s"Temperature received: $value, $level")
  }

}
