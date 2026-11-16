package Sensor
import Data.{ EnumTemp}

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

}
