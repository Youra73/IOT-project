package Actor

import Data.EnumForce
import Data.EnumNote
import Sensor.message_by_object.{Force, ForceFormat, WrongNoteFormat, StartSession, StopSession}
import akka.actor._

/**
 * Create the thread for the force actor
 * */
class ForceActor(actorRoast : ActorRef)extends Actor{
  val score = List("sol", "sol", "sol", "mib", "sib", "sol", "mib", "sib", "sol")

  override def receive: Receive = {
    waiting
  }

  def waiting: Receive = {
    case StartSession => context.become(checkNote(0, 0))
    case _: Force => ()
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
      case finalVal if finalVal <= 200 => Some(ForceFormat(value, note, EnumForce.soft))
      case finalVal if finalVal >= 600 => Some(ForceFormat(value, note, EnumForce.hard))
      case _ => None
    }
  }
  /**
   * Check if the played note matched the expected note
   *
   * @param index : index of the score list
   * @param compteur : number of wrong notes
   * @return a Receive that sends a WrongNoteFormat message to the RoastActor if the note is incorrect
   * */
    def checkNote(index : Int, compteur: Int) : Receive = {
      case Force(value, note) =>
        checkIfWorth(value, note).foreach(actorRoast ! _)
        if(note == score(index)){
          if (index + 1 >= score.length) context.become(waiting)
          else context.become(checkNote(index + 1, compteur))
        } else {
          actorRoast ! WrongNoteFormat(note, score(index), "Wrong note", compteur + 1)
          context.become(checkNote(index, compteur + 1))
        }
      case StopSession => context.become(waiting)
      case StartSession => context.become(checkNote(0,0))
    }
}