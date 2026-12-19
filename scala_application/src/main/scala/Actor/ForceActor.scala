package Actor

import Data.EnumForce
import Data.EnumNote
import Sensor.message_by_object.{Force, ForceFormat, WrongNoteFormat, End, StartSession, StopSession}
import akka.actor._
import scala.concurrent.duration._
import Music.PlayMusic

/**
 * Create the thread for the force actor
 * */
class ForceActor(actorRoast : ActorRef)extends Actor{
  val score = List("Sol", "Sol", "Sol", "Mi_b", "Si_b", "Sol", "Mi_b", "Si_b", "Sol")
  val musicplayer = new PlayMusic()

  override def receive: Receive = {
    waiting
  }

  /**
   * Before the Start button: notes are ignored and there is no timeout
   * */
  def waiting: Receive = {
    case StartSession =>
      context.setReceiveTimeout(Duration.Undefined)
      context.become(running)
    case _ : Force =>
      print("la session n'a pas encore commencé")
  }

  /**
   * Once the session has started, begin receiving force data
   * */
  def running: Receive = {
    case Force(value, note) =>
      context.become(checkNote(0))

    case StopSession =>
      context.become(waiting)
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
        context.setReceiveTimeout(Duration.Undefined)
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

        println(s"Note reçue : $note | Note attendue : ${score(index)} | Index : $index")
        if(note == score(index)){
          context.become(checkNote(index + 1))
        }
        else{
          val pressure =
            if (value <= 200) "Soft pressure"
            else if (value >= 600) "Hard pressure"
            else "Normal pressure"

          actorRoast ! WrongNoteFormat(pressure, note, score(index), "Wrong note")
          context.become(checkNote(index + 1))
        }
        if(index == score.length - 1){
          context.setReceiveTimeout(20.seconds)
          context.become(checkNote(0))
        }

      case ReceiveTimeout =>
        endConcert()
      case StopSession    =>
        endConcert()
    }
  /**
   * ends the concert, asks the RoastActor for a closing sentence and goes back to waiting
   * */
  private def endConcert(): Unit = {
    context.setReceiveTimeout(Duration.Undefined) // no more timeout while waiting
    actorRoast ! End("le concert est terminé")
    context.become(waiting)
  }
}