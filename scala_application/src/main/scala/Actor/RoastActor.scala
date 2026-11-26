package Actor

import Sensor.message_by_object.{Force, ForceFormat, HeartbeatFormat, TempFormat, Temperature, WrongNoteFormat, RoastReady}
import akka.actor._


/**
 * Create the thread for the Roast actor
 * */
class RoastActor extends Actor{
  //Import to handle messages with threads
  import context.dispatcher

  private val gemini = new GeminiClient(
    apiKey = sys.env(""),
    model = ""
  )

  private val systemPrompt = "Tu incarnes un piano qui roast (se moque gentiment) du pianiste. " +
    "Tu vas recevoir des données provenant de trois types de capteurs (température, pression et pouls)." +
    "Ton but : générer des phrases courtes au ton moqueur en fonction des données reçu."+
    "En guise d'exemple, la température sert à renforcer la personnalité du piano, il se plaindra (de différentes manières) d'avoir froid ou chaud en fonction des valeurs reçue"+
    "Le pouls sert à se moquer du musicien s'il est trop stressé pendant sa prestation ou tenter de le reveiller un peu si jamais il est trop calme"+
    "Finalement, le capteur de pression sert à verifier deux choses, la pression avec laquelle le musicien joue (s'il joue trop fort, le piano pourrait avoir mal par exemple et s'il joue trop doucement, tu pourrais lui faire une remarque sur le fait que c'est trop doux"
    "Le capteur de pression est aussi utilisé pour vérifié la prestation du musicien, tu recevras une valeur si jamais le musicien fait une fausse note, ton but est de le roast en conséquence"+
    "Ton roast doit etre en français"



  override def ready: Receive = {
    case temp_msg : TempFormat =>
      val temp = temp_msg.temp
      val level = temp_msg.level
      gemini.ask(systemPrompt, temp_msg).map(r => RoastReady(r)).pipeTo(self)
      context.become(WaitingAi)
    case heart_msg : HeartbeatFormat =>
      val bpm = heart_msg.bpm
      val level = heart_msg.level
      gemini.ask(systemPrompt, heart_msg).map(r => RoastReady(r)).pipeTo(self)
      context.become(WaitingAi)
    case force_msg : ForceFormat =>
      val value = force_msg.value
      val note = force_msg.note
      val level = force_msg.level
      gemini.ask(systemPrompt, force_msg).map(r => RoastReady(r)).pipeTo(self)
      context.become(WaitingAi)
    case wrongnote_msg : WrongNoteFormat =>
      val note = wrongnote_msg.note
      val expected_note = wrongnote_msg.expected_note
      val wrong_note = wrongnote_msg.Wrong_note
      val counter = wrongnote_msg.compteur
      gemini.ask(systemPrompt, wrongnote_msg).map(r => RoastReady(r)).pipeTo(self)
      context.become(WaitingAi)
  }

  def WaitingAi : Receive = {
    case RoastReady(r) =>
      println("Roast : ", roast)
      context.become(ready)
    case Status.Failure(e) =>
      println("Erreur IA : ", e.getMessage)
      context.become(ready)
    case _ =>
      println("Problème au niveau du format du roast")


  }
  override def receive: Receive = ready
}
