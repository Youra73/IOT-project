package Network.API

import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.marshalling.sse.EventStreamMarshalling._
import Sensor.{SensorParser, SensorStream}
import akka.NotUsed
import akka.http.scaladsl.model.sse.ServerSentEvent
import akka.http.scaladsl.model.{ContentTypes, HttpEntity, StatusCodes}
import akka.http.scaladsl.server.Directives.{as, complete, entity, get, path, pathEnd, pathPrefix, post}
import akka.stream.scaladsl.Source
import akka.http.scaladsl.server.Route

import scala.concurrent.duration.DurationInt
import scala.util.{Failure, Success}

class Routes(stream: SensorStream, roastSource: Source[String, NotUsed], history: () => Vector[String]) {

  val routesSensor : Route= {
    path("sensor") {
      post {
        entity(as[String]) { body => // entity -> read the body of the request
          SensorParser.parse(body) match {
            case Success(data) =>
              stream.push(data)
              complete(StatusCodes.Accepted)
            case Failure(e) =>
              complete(StatusCodes.BadRequest, e.getMessage)
          }
        }
      }
    }
  }

  val routesRoast: Route = {
    pathPrefix("roasts") {
      // GET /api/roasts/stream : SSE flow
      path("stream") {
        get {
          complete(
            roastSource
              .map(r => ServerSentEvent(r)) // convert each string into an SSE format (format for the event)
              .keepAlive(15.seconds, () => ServerSentEvent.heartbeat) // if nothing is sent for 15 secondes a false data is sent to avoid to kill the server
          )
        }
      } ~
        // GET /api/roasts/latest : last roast
        path("latest") {
          get {
            history().lastOption match {
              case Some(r) => complete(HttpEntity(ContentTypes.`application/json`, ujson.Obj("roast" -> r).render()))
              case None    => complete(StatusCodes.NotFound)
            }
          }
        } ~
        // GET /api/roasts : list of the lasted roasts
        pathEnd {
          get {
            complete(HttpEntity(ContentTypes.`application/json`, ujson.Arr.from(history()).render()))
          }
        }
    }
  }
}
