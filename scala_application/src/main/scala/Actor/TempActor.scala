package Actor

import Sensor.message_by_object.{TempFormat, Temperature, StartSession, StopSession}
import Data.{EnumTemp}
import akka.actor._

/**
 * Create the thread for the temperature actor
 * */
class TempActor(actorRoast : ActorRef) extends Actor{

  var lastMsgSent = 0L

  override def receive: Receive = {
    waiting
  }

  /**
   * Before the Start button: temperature are ignored and there is no timeout
   * */
  def waiting: Receive = {
    case StartSession =>
      lastMsgSent = 0L
      context.become(running)

    case Temperature(_) =>
      println("La session n'a pas encore commencé")
  }

  /**
   * Once the session has started, begin receiving temperature data
   * */
  def running: Receive = {
    case Temperature(value) =>
      println(s"Temperature reçue : $value")

      val now = System.currentTimeMillis()

      if ((now - lastMsgSent) >= 10000) {
        checkIfWorth(value).foreach(v => actorRoast ! v)
        lastMsgSent = now
      }

    case StopSession =>
      context.become(waiting)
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
