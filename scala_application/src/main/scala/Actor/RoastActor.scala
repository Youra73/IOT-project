package Actor

import Sensor.message_by_object.{End, Force, ForceFormat, HeartbeatFormat, RoastReady, StartSession, TempFormat, Temperature, WrongNoteFormat}
import akka.actor._
import AI.GeminiClient
import akka.pattern.pipe
import Data.EnumTemp
import Data.EnumHeartbeat
import Data.EnumForce
import rx.lang.scala.Observer
import scala.util.Random
import Backup.Backup.backup
import Prompt.Prompt.prompt

/**
 * Create the thread for the Roast actor
 * */
class RoastActor(roasts: Observer[ujson.Obj]) extends Actor{
  //Uses the dispatcher as an ExecutionContext (see geminiclient) to handle asynchronous operation with a thread pool.
  import context.dispatcher


  var previous_level_temp: Option[EnumTemp.Value]  = None
  var previous_heart: Option[EnumHeartbeat.Value] = None
  var previous_pressure : Option[EnumForce.Value] = None
  var id = 0
  var counter = 0

  private val gemini = new GeminiClient(
    apiKey = sys.env.getOrElse("GEMINI_API_KEY",
      throw new IllegalStateException("Variable d'environnement GEMINI_API_KEY manquante")),
    model = "gemini-3.5-flash-lite"
    //gemini-3.8-flash
    //gemini-3.1-flash-lite
    // gemini-3.5-flash-lite
  )

  /**
   * Send date to Gemini AI
   *
   * @return a Receive handling sensor messages
   * */
  def ready: Receive = {
    case StartSession => 
      counter = 0

    case temp_msg : TempFormat =>
      val temp = temp_msg.temp
      val level = temp_msg.level
      val msg = "Il fait actuellement" + temp + "degré," + "voici donc le ressenti du piano : "+ level
      if(previous_level_temp != Some(level)){
        // flux en temps réel
        roasts.onNext(ujson.Obj(
          "type" -> "temperature",
          "value" -> temp_msg.temp,
          "level" -> temp_msg.level.toString,
        ))
        id += 1
        val current_id = id
        gemini.ask(prompt, msg).map(r => {
          val temperature_dico = ujson.Obj(
            "type" -> "temperature",
            "value" -> temp_msg.temp,
            "level" -> temp_msg.level.toString,
            "roast" -> r
          )
          RoastReady(current_id, temperature_dico)
        }).pipeTo(self)
      }
      previous_level_temp = Some(level)
    case heart_msg : HeartbeatFormat =>
      val bpm = heart_msg.bpm
      val level = heart_msg.level
      val msg = "Le musicien est à" + bpm + "de bpm," + "son pouls est donc"+ level
      if(previous_heart != Some(level)){
        roasts.onNext(ujson.Obj(
          "type" -> "heartbeat",
          "value" -> heart_msg.bpm,
          "level" -> heart_msg.level.toString,
        ))
        id += 1
        val current_id = id
        gemini.ask(prompt, msg).map(r => {
          val heartbeat_dico = ujson.Obj(
            "type" -> "heartbeat",
            "value" -> heart_msg.bpm,
            "level" -> heart_msg.level.toString,
            "roast" -> r
          )
          RoastReady(current_id, heartbeat_dico)
        }).pipeTo(self)
      }
      previous_heart = Some(level)
    case wrongnote_msg : WrongNoteFormat =>
        counter+=1
        roasts.onNext(ujson.Obj(
          "type" -> "wrong_note",
          "counter" -> counter))
        if (counter % 2 == 0) {
          val value = wrongnote_msg.value
          val note = wrongnote_msg.note
          val expected_note = wrongnote_msg.expected_note
          val wrong_note = wrongnote_msg.Wrong_note
          println("pour ce roast, le compteur est à :" + counter)
          val msg = "Le musicien a pressé la note" + note + "avec une pression de" + value +", la note attendue était" + expected_note + "il a donc une"+ wrong_note + "son compteur de fausse note est à : "+ counter

          id += 1
          val current_id = id
          val current_counter = counter
          gemini.ask(prompt, msg).map(r => {
            val pressure_dico = ujson.Obj(
              "type" -> "wrong_note",
              "value" -> value,
              "note" -> note,
              "expected_note" -> expected_note,
              "wrong_note" -> wrong_note,
              "counter" -> counter,
              "roast" -> r
            )
            RoastReady(current_id, pressure_dico)
          }).pipeTo(self)
        }
    case end_msg : End =>
      val msg = end_msg.str
      id = -1
      val current_id = id
      gemini.ask(prompt, msg).map(r => {
        val end_dico = ujson.Obj(
          "type" -> "end",
          "message" -> msg,
          "roast" -> r
        )
        RoastReady(current_id, end_dico)
      }).pipeTo(self)

    case RoastReady(id, r) =>
      val randomRoast = Random.nextInt(backup.length)
      val roast = backup(randomRoast)
      val backup_dico = ujson.Obj(
        "type" -> "backup",
        "roast" -> roast
      )
      if (r("roast").str.length < 10){
        roasts.onNext(backup_dico)
      }
      else{
        roasts.onNext(r)
      }

      if (id == -1) {
        context.system.terminate()
      }

    case Status.Failure(e) =>
      val randomRoast = Random.nextInt(backup.length)
      val roast = backup(randomRoast)
      println(s"Backup roast : ${roast}")

      val backup_dico = ujson.Obj(
        "type" -> "backup",
        "roast" -> roast
      )

      roasts.onNext(backup_dico)

      context.become(ready)

    case _ => throw new Exception("An issue with the roast actor")

  }



  //when we receive a message, we call the ready function
  override def receive: Receive = ready
}