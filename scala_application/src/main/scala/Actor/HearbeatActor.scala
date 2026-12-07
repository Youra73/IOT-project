package Actor

import Data.EnumHeartbeat
import Sensor.message_by_object.{HeartBeat, HeartbeatFormat}
import akka.actor._

/**
 * Create the thread for the heartbeat actor
 * */
class HearbeatActor(actorRoast : ActorRef) extends Actor{

  var lastMsgSent = 0L
  override def receive: Receive = {
    case HeartBeat(value) =>
      println(s"Heartbeat reçu : $value")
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
   * Check the value (BPM) of the data to determine the user's state
   *
   * @param value : user's BPM
   * @return an Option data containing the user's state while he is playing
   * */
  def checkIfWorth(value : Double) : Option[HeartbeatFormat] = {
    value match {
      case finalVal if finalVal <= 50 => Some(HeartbeatFormat(value, EnumHeartbeat.reallyChill))
      case finalVal if 50 < finalVal && finalVal <= 70 => Some(HeartbeatFormat(value, EnumHeartbeat.chill))
      case finalVal if 90 <= finalVal&& finalVal < 100 => Some(HeartbeatFormat(value, EnumHeartbeat.stressed))
      case finalVal if finalVal >= 100 => Some(HeartbeatFormat(value, EnumHeartbeat.reallyStressed))
      case _ => None
    }
  }

}
