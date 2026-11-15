package Network

import Sensor.SensorStream

import java.io.{BufferedReader, InputStreamReader}
import java.net.ServerSocket
import scala.util.{Failure, Success, Try}
import Sensor.SensorParser.parse

class Communication {

  /**
   * Try to listen on a dedicated port for the sensor stream to receive
   * the data from the arduino
   *
   * @param port : Integer which represent the port on the server socket scala
   * @param stream : a SensorStream object where all the stream go to be treated by the application
   * */
  def listen(port:Int, stream:SensorStream): Unit = {
    val server = new ServerSocket(port)

    while (true){
      val clientPython = server.accept()

      Try{
        val bufferIn = new BufferedReader(new InputStreamReader(clientPython.getInputStream))

        Iterator.continually(bufferIn.readLine()).takeWhile(_ != null).foreach{
          line =>
            parse(line) match {
              case Success(data) => stream.push(data)
              case Failure(error) => println(s"Something wrong with the data received from the python client : $error")
            }
        }
      }
      clientPython.close()
    }

  }
}
