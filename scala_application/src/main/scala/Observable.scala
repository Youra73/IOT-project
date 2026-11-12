import message_by_object.{Force, HeartBeat, Temperature, ReadingData}
import rx.lang.scala.subjects.PublishSubject



class Observable {
  val readings = PublishSubject[ReadingData]()

  // ici qu on va enregistrer nos ≠ acteurs
  readings.subscribe()

  // ici la méthode qui va s executer pour ajouter les datas sur le flux
  readings.onNext(Force(1))


}
