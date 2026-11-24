package Data


/**
 * Determine whether the pressure applied by the user is strong or not
 */
object EnumForce extends Enumeration {
  val hard: Value = Value("Pressing down hardly")
  val reallyHard : Value= Value("Pressing down really hardly")
  val lightly : Value= Value("Pressing down lightly")
  val reallyLightly : Value= Value("Pressing down really lightly")
}

/**
 * Determine whether the temperature of the room is (very) hot or (very) cold
 * */
object EnumTemp extends Enumeration {
  val hot: Value = Value("Hot")
  val reallyHot: Value = Value("Really hot")
  val cold: Value = Value("Cold")
  val reallyCold: Value = Value("Really cold")
}


/**
 * Determine whether is the user is (very) stressed or (very) chill
 * */
object EnumHeartbeat extends Enumeration {
  val chill: Value = Value("Chill")
  val reallyChill: Value = Value("Really chill")
  val stressed: Value = Value("Stressed")
  val reallyStressed: Value = Value("Really stressed")
}


/**
 * Determine whether the user make a right or wrong note
 * */
object EnumNote extends Enumeration {
  val right: Value = Value("Right")
  val wrong: Value = Value("Wrong")
}
