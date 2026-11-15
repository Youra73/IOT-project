package Sensor

import Sensor.message_by_object.{Force, HeartBeat, ReadingData, Temperature}
import akka.actor.ActorRef
import rx.lang.scala.subjects.PublishSubject



class SensorStream (forceActor: ActorRef,
                    tempActor: ActorRef,
                    heartActor: ActorRef){

  val readings = PublishSubject[ReadingData]()

  /**
   * Subscribe the observer to the observable readings
   * and prepare the method adapted to the type of sensor
   */
  readings.subscribe( data => data match {
      case force: Force => forceActor ! force
      case temp: Temperature => tempActor ! temp
      case heartbeat: HeartBeat => heartActor ! heartbeat
    }
  )

  /**
   * Method called to push data on the observable
   *
   * @param data : ReadingData format representing the data received from the sensors
   * */
  def push(data: ReadingData): Unit = readings.onNext(data)

}
