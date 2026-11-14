import akka.actor._
import message_by_object.{ReadingData, Temperature}

class TempActor extends Actor{
  override def receive: Receive = {
    case Temperature(value) =>
      treatData(value)
  }

  def treatData(value:Double): Unit = {
    println(s"Temperature receive by temp sensor: $value")
  }

}
