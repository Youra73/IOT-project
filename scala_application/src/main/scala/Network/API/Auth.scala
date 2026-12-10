package Network.API

import java.security.{MessageDigest, SecureRandom}
import java.util.Base64

/** Checks the password and manages the session tokens. */
class Auth(password: String) {
  @volatile private var tokens = Set.empty[String]
  private val random = new SecureRandom()

  /** Some(token) if the password is correct, None otherwise. */
  def login(attempt: String): Option[String] =
    if (MessageDigest.isEqual(attempt.getBytes("UTF-8"), password.getBytes("UTF-8"))) {
      val token = newToken()
      tokens += token
      Some(token)
    } else None

  def isValid(token: String): Boolean = tokens.contains(token)

  private def newToken(): String = {
    val bytes = new Array[Byte](32)
    random.nextBytes(bytes)
    Base64.getUrlEncoder.withoutPadding.encodeToString(bytes)
  }
}