package Actor

import Sensor.message_by_object.Temperature
import akka.actor._


/**
 * Create the thread for the temperature actor
 * */
class TempActor extends Actor{
  override def receive: Receive = {
    case Temperature(value) =>
      treatData(value)
  }

  def treatData(value:Double): Unit = {
    println(s"Temperature receive by temp sensor: $value")
  }

}
