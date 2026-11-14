import akka.actor._
import message_by_object.{ HeartBeat, ReadingData}

class HearbeatActor extends Actor{
  override def receive: Receive = {
    case HeartBeat(value) =>
      println(s"Heartbeats receive by heart sensor: $value")
      value
  }
}
