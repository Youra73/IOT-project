package Network.API

import Sensor.{SensorParser, SensorStream}
import Sensor.message_by_object.{Force, HeartBeat, Temperature}
import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.marshalling.sse.EventStreamMarshalling._
import akka.http.scaladsl.model.{ContentTypes, HttpEntity, StatusCodes}
import akka.http.scaladsl.model.sse.ServerSentEvent
import akka.http.scaladsl.server.Directives._
import akka.stream.OverflowStrategy
import akka.stream.scaladsl.{BroadcastHub, Keep, Source}
import ch.megard.akka.http.cors.scaladsl.CorsDirectives._
import rx.lang.scala.Observable

import scala.concurrent.Future
import scala.concurrent.duration._
import scala.util.{Failure, Success}

/**
 * Server HTTP
 *
 * @param stream : the entry : buffer (publish and subscribe) who contains data from Arduino
 * @param roasts : the exit : buffer observable who contains the roast for the musician
 *
 * @see the source used to completed this task :
 *      https://doc.akka.io/libraries/akka-http/current/common/sse-support.html
 * */
class HttpAPI (stream: SensorStream, roasts: Observable[String]) (implicit system: ActorSystem) {

  @volatile private var history = Vector.empty[String]

  // convert publish and subscribe in Akka in Source format for akka stream
  // queue : contains the roasts, roastSource : what actor will consume (in SSE format)
  private val (queue, roastSource) = Source.queue[String](64, OverflowStrategy.dropHead)
                                            .toMat(BroadcastHub.sink[String])(Keep.both)
                                            .run()

  // offer() <=> push for publish and subscribe in akka
  roasts.subscribe(r => queue.offer(r))

  val routes = cors() {   // ‘cor()’ allows you to wrap the entire body of a request
    pathPrefix("api") {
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
      } ~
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
              history.lastOption match {
                case Some(r) => complete(HttpEntity(ContentTypes.`application/json`, ujson.Obj("roast" -> r).render()))
                case None    => complete(StatusCodes.NotFound)
              }
            }
          } ~
          // GET /api/roasts : list of the lasted roasts
          pathEnd {
            get {
              complete(HttpEntity(ContentTypes.`application/json`, ujson.Arr.from(history).render()))
            }
          }
      }
    }
  }

  /**
   * Start the server at the port 8080 by default
   *
   * @param port : port 8080 (by default) opened to have access to teh server http in scala
   * */
  def start(port: Int = 8080): Future[Http.ServerBinding] =
    Http().newServerAt("0.0.0.0", port).bind(routes)
}