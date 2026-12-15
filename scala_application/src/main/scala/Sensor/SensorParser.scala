package Sensor

import Sensor.message_by_object.{Force, HeartBeat, ReadingData, Temperature}

import scala.util.{Try, Success, Failure}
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
  def parse(jsonData: String): Try[ReadingData] = for {
      json    <- Try(ujson.read(jsonData))
      sensor  <- Try(json("sensor").str)
      value   <- Try(json("value").num)
      reading <- sensor match {
               case "Force" => Try(json("note").str).map(note => Force(value, note))
               case "Heartbeat" => Success(HeartBeat(value.toInt))
               case "Temperature" => Success(Temperature(value))
               case other => Failure(new IllegalArgumentException(s"Unknown sensor : $other"))
             }
    } yield reading


}
