package API


//Events send by Scala app to GSM*/
object JsonFormat {
  sealed trait Event

  case class NotePlayedEvent(note: String, force: Double) extends Event
  case class WrongNoteEvent(note: String, expected: String, count:Int) extends Event
  case class RoastEvent(text:String) extends Event
  case class DeviceStatus(device: String, connected: Boolean) extends Event

  //Transform the event into a JSON for the front**/
  def toJson(event: Event): String = {
    val json = event match {
      case NotePlayedEvent(note, force) =>
        ujson.Obj("type" -> "note_played", "note" -> note, "force" -> force)
      case WrongNoteEvent(note, expected, count) =>
        ujson.Obj("type" -> "wrong_note", "note" -> note, "expected" -> expected, "count" -> count)
      case RoastEvent(text) =>
        ujson.Obj("type" -> "roast", "text" -> text)
      case DeviceStatus(device, connected) =>
        ujson.Obj("type" -> "device_status", "device" -> device, "connected" -> connected)
    }
    json.render()
  }
}

