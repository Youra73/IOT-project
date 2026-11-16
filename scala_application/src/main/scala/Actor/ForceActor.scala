package Actor

import Data.EnumForce
import Sensor.message_by_object.{Force, ForceFormat}
import akka.actor._

/**
 * Create the thread for the force actor
 * */
class ForceActor(actorRoast : ActorRef)extends Actor{
  override def receive: Receive = {
    case Force(value, note) =>
      treatData(value, note)
  }


  def treatData(value:Double, note:String): Unit = {
    println(s"Force receive by force sensor: $value and $note")
  }

  /**
   * Check the value (pressing on the note) and which note is played by the user
   *
   * @param value : pressing on the note
   * @param note : which note is played
   * @return an Option data containing the state of the
   *         note (pressing and which one) while he is playing
   * */
  def checkIfWorth(value : Double, note:String) : Option[ForceFormat] = {
    value match {
      case finalVal if finalVal <= 100 => Some(ForceFormat(value, note, EnumForce.reallyLightly))
      case finalVal if finalVal <= 300 => Some(ForceFormat(value, note, EnumForce.lightly))
      case finalVal if finalVal <= 600 => Some(ForceFormat(value, note, EnumForce.hard))
      case finalVal if finalVal <= 1023 => Some(ForceFormat(value, note,  EnumForce.reallyHard))
      case _ => None
    }

    // code a modif pour faire la verif de note etc mais a voir avec le grp
  }
}
