package Data


object EnumForce extends Enumeration {
  val hard: Value = Value("Pressing down hardly")
  val reallyHard : Value= Value("Pressing down really hardly")
  val lightly : Value= Value("Pressing down lightly")
  val reallyLightly : Value= Value("Pressing down really lightly")
}

object EnumTemp extends Enumeration {
  val hot: Value = Value("Hot")
  val reallyHot: Value = Value("Really hot")
  val cold: Value = Value("Cold")
  val reallyCold: Value = Value("Really cold")
}

object EnumHeartbeat extends Enumeration {
  val chill: Value = Value("Chill")
  val reallyChill: Value = Value("Really chill")
  val stressed: Value = Value("Stressed")
  val reallyStressed: Value = Value("Really stressed")

}


