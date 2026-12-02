package Actor

import Data.EnumForce
import Data.EnumNote
import Sensor.message_by_object.{Force, ForceFormat, WrongNoteFormat}
import akka.actor._

/**
 * Create the thread for the force actor
 * */
class ForceActor(actorRoast : ActorRef)extends Actor{
  var lastMsgSent = 0L
  val score = List("sol", "sol", "sol", "mib", "sib", "sol", "mib", "sib", "sol")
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
      case finalVal if finalVal <= 200 => Some(ForceFormat(value, note, EnumForce.soft))
      case finalVal if finalVal >= 600 => Some(ForceFormat(value, note, EnumForce.hard))
      case _ => None
    }
  }
  /**
   * Check if the played note matched the expected note
   *
   * @param index : index of the score list
   * @return a Receive that sends a WrongNoteFormat message to the RoastActor if the note is incorrect
   * */
    def checkNote(index : Int) : Receive = {
      case Force(value, note) =>
        if(note == score(index)){
          println(s"Bonne note : $note")
          context.become(checkNote(index + 1))
        }
        else{
          println(s"Mauvaise note : $note")
          compteur += 1
          println(compteur)
          actorRoast ! WrongNoteFormat(note, score(index), "Wrong note", compteur)
          context.become(checkNote(index + 1))
        }
        if(index == score.length - 1){
          context.become(checkNote(0))
        }
        println(s"Force reçue : $value")
        val now = System.currentTimeMillis()
        if((now - lastMsgSent) >= 10000) {
          checkIfWorth(value, note).foreach(actorRoast ! _)
          lastMsgSent = now
        }
        else{
          println("Donnée ignorée : délai de 10 secondes non écoulé")
        }
      //faudrait ajouter un cas ou on arrete la partition quand on reçoit aucune donnée pendant un certain temps (a test avec matos)
    }
}

