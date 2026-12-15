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
  var waitingRoasts = Map.empty[Int, ujson.Obj]
  var next = 1

  val backup : List[String] = List("Même Beethoven aurait préféré rester sourd.",
  "Je suis un piano, pas un punching-ball !",
  "Tu comptes jouer une mélodie ou invoquer la pluie ?",
  "Mes touches demandent un arrêt maladie.",
  "Je crois que même un enfant qui tape au hasard ferait mieux.",
  "C'était une interprétation libre... très libre.",
  " Mozart vient de se retourner dans sa tombe.",
  "Tu as pensé à accorder tes doigts avant de jouer ?",
  "Je ne savais pas que le chaos avait une partition.",
  "Chaque fausse note me rapproche un peu plus de la retraite.",
  "Tu joues avec tes mains ou avec tes coudes ?",
  "Même mes touches noires veulent prendre leurs distances.",
  "J'ai connu des sonneries de téléphone plus mélodieuses.",
  "Tu viens de donner une nouvelle définition au mot improvisation.",
  "Je vais finir par regretter les cours de piano.",
  "Il paraît que la musique adoucit les mœurs. Pas celle-ci.",
  "Tu devrais peut-être essayer avec les yeux ouverts.",
  "Mes cordes viennent de déposer une plainte.",
  "Ce n'est pas du jazz, c'est un accident industriel.",
  "Je pensais être un instrument de musique, pas un instrument de torture.")



  private val gemini = new GeminiClient(
    apiKey = "",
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
    "Le capteur de pression est aussi utilisé pour vérifier la prestation du musicien, tu recevras une valeur si jamais le musicien fait une fausse note, ton but est de le roast en conséquence. Tu recevras les deux informations dans le meme prompt, tu as 50% de chance de faire l'un ou l'autre (donc soit un roast de pression soit de fausse note) +" +
    "En plus de cela, tu recevras un compteur, il s'agit de son compteur de fausse note, n'hésite pas à etre plus sympa avec lui si il s'agit de sa premiere fausse note (donc que le compteur est à 1)"+
    "Egalement, lorsque le concert est terminé, tu recevras un message \"Le concert est terminé\", dans ce cas trouve une phrase de cloture"+
    "Ton roast doit etre en français et les phrases doivent etre vraiment courtes (environ 10 mots). En plus de cela, fait varier tes roasts, ne dis aucun gros mots, tu peux être trash en restant non vulgaire si tu le veux."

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