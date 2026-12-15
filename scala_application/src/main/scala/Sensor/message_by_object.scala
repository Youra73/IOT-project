package Sensor
import Data.{EnumForce, EnumHeartbeat, EnumTemp}
import ujson.Obj

/**
 * All the type of data that will be manipulated by the application to respect convention
 * */
object message_by_object {
  sealed trait ReadingData

  case class Force(value: Double, note: String) extends ReadingData
  case class HeartBeat(bpm: Int) extends ReadingData
  case class Temperature(celsius: Double) extends ReadingData

  //format of the message to send to the RoastActor
  case class TempFormat(temp: Double, level : EnumTemp.Value)
  case class HeartbeatFormat(bpm: Double, level : EnumHeartbeat.Value)
  case class ForceFormat(value: Double, note: String, level : EnumForce.Value)
  case class WrongNoteFormat(value: String, note : String, expected_note : String, Wrong_note : String)
  case class RoastReady(id : Int, roast: ujson.Obj)
  case class End(str : String)

  // commands sent by the API to start/stop a performance
  case object StartSession
  case object StopSession
}