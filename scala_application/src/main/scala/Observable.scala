import message_by_object.ReadingData
import rx.lang.scala.subjects.PublishSubject

class Observable {
  val readings = PublishSubject[ReadingData]()

}
