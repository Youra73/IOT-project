package Actor

import Sensor.message_by_object.{Force, ForceFormat, HeartbeatFormat, TempFormat, Temperature, WrongNoteFormat, RoastReady, End}
import akka.actor._
import AI.GeminiClient
import akka.pattern.pipe
import Data.EnumTemp
import Data.EnumHeartbeat
import Data.EnumForce
import rx.lang.scala.Observer


/**
 * Create the thread for the Roast actor
 * */
class RoastActor(roasts: Observer[String]) extends Actor{
  //Uses the dispatcher as an ExecutionContext (see geminiclient) to handle asynchronous operation with a thread pool.
  import context.dispatcher


  var previous_level_temp: Option[EnumTemp.Value]  = None
  var previous_heart: Option[EnumHeartbeat.Value] = None
  var previous_pressure : Option[EnumForce.Value] = None
  var id = 0
  var counter = 0
  var waitingRoasts = Map.empty[Int, String]
  var next = 1
  var temperature_dico = ujson.Obj()
  var heartbeat_dico = ujson.Obj()
  var pressure_dico = ujson.Obj()
  var counter_dico = ujson.Obj()
  private val gemini = new GeminiClient(
    apiKey = "AQ.Ab8RN6IPjevQ7SAG4uIV6D_wpD_Lh8IiBqzZkitOC6v6i46o7A",
    model = "gemini-3.5-flash-lite"
    //gemini-3.8-flash
    //gemini-3.1-flash-lite
    // gemini-3.5-flash-lite
  )

  //Defining the prompt
  private val prompt = "Tu incarnes un piano qui roast (se moque gentiment) du pianiste. " +
    "Tu vas recevoir des données provenant de trois types de capteurs (température, pression et pouls)." +
    "Ton but : générer des phrases courtes au ton moqueur en fonction des données reçu."+
    "En guise d'exemple, la température sert à renforcer la personnalité du piano, il se plaindra (de différentes manières) d'avoir froid ou chaud en fonction des valeurs reçue"+
    "Le pouls sert à se moquer du musicien s'il est trop stressé pendant sa prestation ou tenter de le reveiller un peu si jamais il est trop calme"+
    "Finalement, le capteur de pression sert à verifier deux choses, la pression à laquelle le musicien joue (s'il joue trop fort, le piano pourrait avoir mal par exemple et s'il joue trop doucement, tu pourrais lui faire une remarque sur le fait que c'est trop doux"+
    "Le capteur de pression est aussi utilisé pour vérifié la prestation du musicien, tu recevras une valeur si jamais le musicien fait une fausse note, ton but est de le roast en conséquence. En plus de cela, tu recevras un compteur, il s'agit de son compteur de fausse note, n'hésite pas à etre plus sympa avec lui si il s'agit de sa premiere fausse note (donc que le compteur est à 1)"+
    "Egalement, lorsque le concert est terminé, tu recevras un message \"Le concert est terminé\", dans ce cas trouve une phrase de cloture"+
    "Ton roast doit etre en français et les phrases doivent etre vraiment courtes (environ 10 mots). En plus de cela, fait varier tes roasts et ne dit aucun gros mots."


  /**
   * Send date to Gemini AI
   *
   * @return a Receive handling sensor messages
   * */
  def ready: Receive = {
    case temp_msg : TempFormat =>
      val temp = temp_msg.temp
      val level = temp_msg.level
      val msg = "Il fait actuellement" + temp + "degré," + "voici donc le ressenti du piano : "+ level
      temperature_dico = ujson.Obj(
        "type" -> "temperature",
        "value" -> temp_msg.temp,
        "level" -> temp_msg.level.toString,
        "roast" -> msg
      )
      if(previous_level_temp != Some(level)){
        id += 1
        val current_id = id
        gemini.ask(prompt, msg).map(r => RoastReady(current_id,r)).pipeTo(self)
      }
      previous_level_temp = Some(level)
    case heart_msg : HeartbeatFormat =>
      val bpm = heart_msg.bpm
      val level = heart_msg.level
      val msg = "Le musicien est à" + bpm + "de bpm," + "son pouls est donc"+ level
      heartbeat_dico = ujson.Obj(
        "type" -> "heartbeat",
        "value" -> heart_msg.bpm,
        "level" -> heart_msg.level.toString,
        "roast" -> msg
      )
      if(previous_heart != Some(level)){
        id += 1
        val current_id = id
        gemini.ask(prompt, msg).map(r => RoastReady(current_id, r)).pipeTo(self)
      }
      previous_heart = Some(level)

    case force_msg : ForceFormat =>
      val value = force_msg.value
      val note = force_msg.note
      val level = force_msg.level
      val msg = "Le musicien a pressé la note" + note + "avec une force de" + value + "le niveau de pression est donc de : "+ level
      pressure_dico = ujson.Obj(
        "type" -> "Force",
        "value" -> force_msg.value,
        "level" -> force_msg.level.toString,
        "roast" -> msg
      )
      if(previous_pressure != Some(level)){
        id += 1
        val current_id = id
        gemini.ask(prompt, msg).map(r => RoastReady(current_id, r)).pipeTo(self)
      }
      previous_pressure = Some(level)
    case wrongnote_msg : WrongNoteFormat =>
      if (wrongnote_msg.value >= 40){
        counter+=1
        println(s"Mauvaise note : wrongnote_msg.note")
        val note = wrongnote_msg.note
        val expected_note = wrongnote_msg.expected_note
        val wrong_note = wrongnote_msg.Wrong_note
        println("pour ce roast, le compteur est à :" + counter)
        val msg = "Le musicien a pressé la note" + note + ", la note attendue était" + expected_note + "il a donc une"+ wrong_note + "son compteur de fausse note est à : "+ counter
        counter_dico = ujson.Obj(
          "type" -> "Counter",
          "value" -> counter,
          "roast" -> msg
        )
        id += 1
        val current_id = id
        gemini.ask(prompt, msg).map(r => RoastReady(current_id,r)).pipeTo(self)
      }
    case end_msg : End =>
      val msg = end_msg.str
      id += 1
      val current_id = id
      gemini.ask(prompt, msg).map(r => RoastReady(current_id,r)).pipeTo(self)


    case RoastReady(id, r) =>
      waitingRoasts += (id -> r)

      while (waitingRoasts.contains(next)) {
        println(s"Roast : ${waitingRoasts(next)}")

        waitingRoasts -= next
        next += 1
      }

    case Status.Failure(e) =>
      println(s"Erreur IA : ${e.getMessage}")
      context.become(ready)

  }



  //when we receive a message, we call the ready function
  override def receive: Receive = ready
}
