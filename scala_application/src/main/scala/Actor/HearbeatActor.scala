package Actor

import Sensor.message_by_object.HeartBeat
import akka.actor._

/**
 * Create the thread for the heartbeat actor
 * */
class HearbeatActor extends Actor{
  override def receive: Receive = {
    case HeartBeat(value) =>
      treatData(value)
  }

  def treatData(value:Int): Unit = {
    println(s"Heartbeats receive by heart sensor: $value")
  }
}
