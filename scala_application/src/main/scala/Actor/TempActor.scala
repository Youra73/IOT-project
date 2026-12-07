package Actor

import Sensor.message_by_object.{TempFormat, Temperature}
import Data.{EnumTemp}
import akka.actor._

/**
 * Create the thread for the temperature actor
 * */
class TempActor(actorRoast : ActorRef) extends Actor{
  var lastMsgSent = 0L
  override def receive: Receive = {
    case Temperature(value) =>
      println(s"Temperature reçue : $value")
      val now = System.currentTimeMillis()
      if((now - lastMsgSent) >= 10000) {
        checkIfWorth(value).foreach(v => actorRoast ! v )
        lastMsgSent = now
      }
      //else{
      //  println("Donnée ignorée : délai de 10 secondes non écoulé")
      //}
  }

  /**
   * Check if the temperature is worth sending to the roast actor
   *
   * @param value : value of the temperature
   * @return Some(TempFormat) with the level of temperature, None otherwise
   * */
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
