import akka.actor._
import message_by_object.{ HeartBeat, ReadingData}

class HearbeatActor extends Actor{
  override def receive: Receive = {
    case HeartBeat(value) =>
      treatData(value)
  }

  def treatData(value:Int): Unit = {
    println(s"Heartbeats receive by heart sensor: $value")
  }
}
