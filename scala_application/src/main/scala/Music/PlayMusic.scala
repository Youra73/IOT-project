package Music

import javax.sound.midi.MidiSystem

class PlayMusic {
  val synthetiser = MidiSystem.getSynthesizer()
  synthetiser.open()
  val channel = synthetiser.getChannels()(0)


  /**
   * Play the sound of the note
   *
   * @param note : Which note is played
   * @param intensity : The intensity of the played notes
   * */
  def playNote(note : String, intensity : String): Unit = {
    val velocity = intensity match {
      case "Soft pressure" => 40
      case "Hard pressure"   => 110
      case _        => 70
    }

    val midi_note = note match {
      case "sol" => 67
      case "mi_b"   => 63
      case "si_b"   => 70
      case _        => -1
    }
    if (midi_note != -1){
      channel.noteOn(midi_note, velocity)
      Thread.sleep(500)
      channel.noteOff(midi_note)

    }
  }
}