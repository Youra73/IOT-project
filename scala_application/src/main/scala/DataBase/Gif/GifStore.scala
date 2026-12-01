package DataBase.Gif

import java.sql.DriverManager

class GifStore {
  private val conn = DriverManager.getConnection("jdbc:sqlite:gifs.db")

  val categoryGif = Map(
    "T_C" -> "cold_temperature",
    "T_H" -> "hot_temperature",
    "T_OK" -> "medium_temperature",
    "P_L" -> "light_pressure",
    "P_OK" -> "medium_pressure",
    "P_H" -> "high_pressure",
    "H_SP" -> "speed_heart",
    "H_SL" -> "slow_heart",
    "H_OK" -> "normal_heart"
  )

  //create the table "gifs"
  conn.createStatement().execute(
    "CREATE TABLE IF NOT EXISTS gifs (id INTEGER PRIMARY KEY, category TEXT NOT NULL, filename TEXT NOT NULL, UNIQUE(category, filename))"
  )


  /**
   * Insert in the table of the gifs the new gif with a category from categoryGif
   * */
  def insert(category: String, filename: String): Unit = synchronized {
    val ps = conn.prepareStatement("INSERT INTO gifs (category, filename) VALUES (?, ?)")
    try {
      val categoryOfTheGif : String = categoryGif.get(category) match {
        case Some(name) => name
        case None       => "lost_category"
      }

      ps.setString(1, categoryOfTheGif)
      ps.setString(2, filename)
      ps.executeUpdate()

    } finally ps.close()
  }


  /**
   * Get a random gif in the category selected
   * */
  def random(category: String): Option[String] = synchronized {
    val ps = conn.prepareStatement(
      "SELECT filename FROM gifs WHERE category = ? ORDER BY RANDOM() LIMIT 1"
    )

    try {
      ps.setString(1, categoryGif.getOrElse(category, category))
      val result = ps.executeQuery()

      try {
        if (result.next() == true) {
          Some(result.getString(1))
        } else None
      } finally result.close()
    } finally ps.close()
  }

}