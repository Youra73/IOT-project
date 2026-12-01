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

  /**
   * Interpret the data received in JSON/String format to transmit it
   * in a ReadingData format appropriate for each sensor actor
   *
   * @param jsonData : data received in JSON format
   * @return Try[ReadingData] : a try Object intended to contain ReadingData in it
   * */
  def parse(jsonData : String): Try[ReadingData] = Try {
    val data =  ujson.read(jsonData)

    val value =  data("value").num
    val typeOfSensor =  data("sensor").str

    typeOfSensor match {
      case "Force" => Force(value, data("note").str) // second parameter translate directly in Force Data to manage errors with Failure
      case "Temperature" => Temperature(value)
      case "Heartbeat" => HeartBeat(value.toInt)
      case error => (throw new IllegalArgumentException(s"Type of sensor not recognised : $error"))
    }
  }

}
