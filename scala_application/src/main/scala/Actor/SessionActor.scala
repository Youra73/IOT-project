package Actor

import Data.EnumForce
import Data.EnumNote
import Sensor.message_by_object.{Force, ForceFormat, WrongNoteFormat, End, StartSession, StopSession}
import akka.actor._

/**
 * Create the thread for the session actor
 * */
class SessionActor(actorTemperature : ActorRef, actorHeartbeat : ActorRef, actorForce : ActorRef)extends Actor{
  override def receive: Receive = waiting

  def waiting: Receive = {
    case StartSession =>
      actorTemperature ! StartSession
      actorHeartbeat ! StartSession
      actorForce ! StartSession

      context.become(running)
  }

  def running: Receive = {
    case StopSession =>
      actorTemperature ! StopSession
      actorHeartbeat ! StopSession
      actorForce ! StopSession

      context.become(waiting)
  }
}
