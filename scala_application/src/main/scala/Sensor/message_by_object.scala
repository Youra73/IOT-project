package Sensor

object message_by_object {
  sealed trait ReadingData

  case class Force(value: Double) extends ReadingData

  case class HeartBeat(bpm: Int) extends ReadingData

  case class Temperature(celsius: Double) extends ReadingData
}
