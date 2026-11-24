package Actor

import Sensor.message_by_object.{Force, ForceFormat, HeartbeatFormat, TempFormat, Temperature, WrongNoteFormat}
import akka.actor._


/**
 * Create the thread for the Roast actor
 * */
class RoastActor extends Actor{
  override def receive: Receive = {
    case TempFormat(value, level) =>
      println(s"[Roast] Température : $value ($level)")
    case HeartbeatFormat(value, level) =>
      println(s"[Roast] Pouls : $value ($level)")
    case ForceFormat(value, note, level) =>
      println(s"[Roast] Pression : $value sur la note $note ($level)")
    case WrongNoteFormat(note, expected, label, counter) =>
      println(s"[Roast] Fausse note : jouée $note, attendue $expected (compteur de fausse note : $counter)")
  }



  def treatData(value:Double, level: Enumeration): Unit = {
    println(s"Temperature received: $value, $level")
  }

}
