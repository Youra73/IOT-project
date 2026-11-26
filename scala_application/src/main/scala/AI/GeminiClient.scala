package AI
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.net.URI
import scala.jdk.FutureConverters._
import scala.concurrent.{Future, ExecutionContext}

class GeminiClient(apiKey : String, model : String) {
  val http = HttpClient.newHttpClient()
  //URL where we send data (google server)
  val url = s"https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"

  //Defining the json format to send the message to the API
  def ask(prompt : String, message :String)
         (implicit ec: ExecutionContext): Future[String] = {
    val json = ujson.Obj(
      "systemInstruction" -> ujson.Obj(
        "parts" -> ujson.Arr(ujson.Obj("text" -> prompt))),
      "contents" -> ujson.Arr(ujson.Obj(
        "parts" -> ujson.Arr(ujson.Obj("text" -> message))))
    )

    //Encapsulate the message in a http request
    val request = HttpRequest.newBuilder(URI.create(url))
      .header("Content-Type", "application/json")
      .header("x-goog-api-key", apiKey)
      .POST(HttpRequest.BodyPublishers.ofString(ujson.write(json)))
      .build()

    //Send the message
    http.sendAsync(request, HttpResponse.BodyHandlers.ofString()).asScala.map { r =>
      if (r.statusCode() != 200)
        throw new RuntimeException(s"Gemini error ${r.statusCode()}: ${r.body()}")
      ujson.read(r.body())("candidates")(0)("content")("parts")(0)("text").str
    }
  }
}