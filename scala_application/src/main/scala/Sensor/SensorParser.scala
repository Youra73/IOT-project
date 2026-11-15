package Sensor

import Sensor.message_by_object.{Force, HeartBeat, ReadingData, Temperature}

import scala.util.{Failure, Try}

/***
 * Typical exemple of the data structure from sensors in json
 *
 * sensor_data = {
 *  "sensor" : type_sensor,
 *  "value": value,
 *  "note": note,
 * }
 *
 */
object SensorParser {

  def parse(jsonData : String): Try[ReadingData] = Try {
    val data =  ujson.read(jsonData)

    val value =  data("value").num
    val note = data("note").str
    val typeOfSensor =  data("sensor").str

    typeOfSensor match {
      case "Force" => Force(value, note)
      case "Temperature" => Temperature(value)
      case "Heartbeat" => HeartBeat(value.toInt)
      case error => (throw new IllegalArgumentException("Type of sensor not recognised : $error"))
    }
  }

}
