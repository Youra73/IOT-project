import akka.actor._
import message_by_object.{Force, ReadingData}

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
