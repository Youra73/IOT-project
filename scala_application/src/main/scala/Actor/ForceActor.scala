package Actor

import Data.EnumForce
import Data.EnumNote
import Sensor.message_by_object.{Force, ForceFormat, WrongNoteFormat}
import akka.actor._

/**
 * Create the thread for the force actor
 * */
class ForceActor(actorRoast : ActorRef)extends Actor{
  val score = List("sol", "sol", "sol", "mib", "sib", "sol")
  var compteur = 0

  override def receive: Receive = {
    checkNote(0)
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
  }

    def checkNote(index : Int) : Receive = {
      case Force(value, note) =>

        checkIfWorth(value, note).foreach(actorRoast ! _)
        if(index >= score.length){
          println("partition terminée")
        }
        else if(note == score(index)){
          context.become(checkNote(index + 1))
        }
        else{
          compteur += 1
          actorRoast ! WrongNoteFormat(note, score(index), "Wrong note", compteur)
        }
    }
}

