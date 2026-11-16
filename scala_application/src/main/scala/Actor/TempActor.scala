package Actor

import Sensor.message_by_object.{TempFormat, Temperature}
import Data.{EnumTemp}
import akka.actor._

/**
 * Create the thread for the temperature actor
 * */
class TempActor(actorRoast : ActorRef) extends Actor{
  override def receive: Receive = {
    case Temperature(value) =>
      treatData(value)
      checkIfWorth(value).foreach(v => actorRoast ! v )
  }

  def treatData(value:Double): Unit = {
    println(s"Temperature receive by temp sensor: $value")
  }

  // add a function to check if a value is worth to be sent to the AI
  def checkIfWorth(value : Double) : Option[TempFormat] = {
    if(value <= 16){ //too cold
      Some(TempFormat(value, EnumTemp.reallyCold))
    }
    else if (16 < value && value <= 19)  {
      Some(TempFormat(value, EnumTemp.cold))
    }
    else if (24 <= value && value < 26)  {
      Some(TempFormat(value, EnumTemp.hot))
    }
    else if(value >= 26){ //too hot
      Some(TempFormat(value, EnumTemp.reallyHot))
    }
    else{ //value is not worth enough
      None
    }
  }

}
