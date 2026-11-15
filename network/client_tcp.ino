//Code that we upload in the Arduino, we won't run it here 

//import for the force sensor
#include <SPI.h>
#include <WiFi101.h>

//import for the temperature sensor
#include "DHT.h"
#define DHTPIN 2
#define DHTTYPE DHT11
DHT dht(DHTPIN, DHTTYPE);

// Wi-Fi configuration
char ssid[] = "unamur_events";
char password[] = "7j59nqbvja";

// IP and port of the Rasperry server
char serverIP[] = "172.16.1.32";
int serverPort = 5000;

WiFiClient client;

// FORCE SENSOR CODE (link : https://www.thegeekpub.com/278037/arduino-force-sensor-tutorial/?srsltid=AYCX9vL9NxFs5OZ6vIbx7cUKZHMTVv9kymY9zNEPDawCu5d6xdXNZdAp)
#define FORCE_SENSOR_PIN A0 

void setup() {
  Serial.begin(9600);

  // Initialize the DHT sensor
  dht.begin();

  // Wi-Fi connection
  Serial.println("Connexion au WiFi");

  while (WiFi.begin(ssid, password) != WL_CONNECTED) {
    Serial.println("Nouvel essai");
    delay(5000);
  }

  Serial.println("WiFi connecte !");
  Serial.println(WiFi.localIP());

  // TCP connection
  connectToServer();
}

void connectToServer() {
  while (!client.connected()) {
    Serial.println("Connexion au Raspberry Pi...");

    if (client.connect(serverIP, serverPort)) {
      Serial.println("Connexion TCP reussie !");
    } else {
      Serial.println("Erreur de connexion TCP !");
      delay(3000);
    }
  }
}
void send_message(String sensor_type, String value, String note) {
    // TCP reconnection
    if (!client.connected()) {
      client.stop();
      connectToServer();
    }

    String message = "{\"sensor\":\"" + sensor_type + "\",\"value\":\"" + value + "\",\"note\":\"" + note + "\"}\n";

    client.print(message); //sending the message to the server
    Serial.print("Message envoye : ");
    Serial.println(message);
    
  }

void loop() {

  //Force sensor
  int analogReading = analogRead(FORCE_SENSOR_PIN);

  
  String forceLevel;

  if (analogReading < 10)
    forceLevel = "NO FORCE DETECTED";
  else if (analogReading < 100)
    forceLevel = "LOW FORCE";
  else if (analogReading < 350)
    forceLevel = "MEDIUM FORCE";
  else
    forceLevel = "HIGH FORCE";

  send_message("force_sensor", forceLevel, "/"); 

  // Temp sensor (link :https://tutoduino.fr/)
  float sens_temp = dht.readTemperature();
  // wait 10 seconds before sending the temperature message to avoid sending too many messages in a short time
  delay(10000);

  send_message("temp_sensor", String(sens_temp), "/"); //if there is a prob, check with NAN (not a number) to see if the sensor is working 

  
  unsigned long timeout = millis();
  while (!client.available() && millis() - timeout < 1000) {
    // wait
  }
  while (client.available()) {
    char response = client.read();
    Serial.print(response);
  }

  delay(1000);
}