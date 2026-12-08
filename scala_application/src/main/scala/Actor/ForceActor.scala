package Actor

import Data.EnumForce
import Data.EnumNote
import Sensor.message_by_object.{Force, ForceFormat, WrongNoteFormat, End}
import akka.actor._
import scala.concurrent.duration._
import Music.PlayMusic

/**
 * Create the thread for the force actor
 * */
class ForceActor(actorRoast : ActorRef)extends Actor{
  var lastMsgSent = 0L
  val score = List("Sol", "Sol", "Sol", "Mi_b", "Si_b", "Sol", "Mi_b", "Si_b", "Sol")
  val musicplayer = new PlayMusic()

  /**
   * Define a timeout after 10 seconds without receiving any data sensor
   * */
  override def preStart(): Unit =
    context.setReceiveTimeout(20.seconds)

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
      case finalVal if finalVal <= 200 =>
        Some(ForceFormat(value, note, EnumForce.soft))


      case finalVal if finalVal >= 600 =>
        Some(ForceFormat(value, note, EnumForce.hard))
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
        if (value <= 200) {
          println("On passe bien dans le son")
          musicplayer.playNote(note, "Soft pressure")
        }
        else if (value >= 600) {
          println("On passe bien dans le son")
          musicplayer.playNote(note, "Hard pressure")
        }
        else{
          musicplayer.playNote(note, "/")
        }

        if(note == score(index)){
          context.become(checkNote(index + 1))
        }
        else{
          actorRoast ! WrongNoteFormat(value.toInt, note, score(index), "Wrong note")
          context.become(checkNote(index + 1))
        }
        if(index == score.length - 1){
          context.become(checkNote(0))
        }
        
        val now = System.currentTimeMillis()
        if((now - lastMsgSent) >= 10000) {
          checkIfWorth(value, note).foreach(actorRoast ! _)
          lastMsgSent = now
        }
        //else{
        //  println("Donnée ignorée : délai de 10 secondes non écoulé")
        //}
      case ReceiveTimeout =>
        actorRoast ! End("le concert est terminé")
    }
}

