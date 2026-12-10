
#include <SPI.h>
#include <WiFi101.h>
#include <WiFiUdp.h>
#include <DHT.h>

// =====================================
// CONFIGURATION WIFI
// =====================================

char ssid[] = "unamur_events";
char password[] = "4vqubmnd3g";

// Adresse du Raspberry Pi
IPAddress serverIP(172, 16, 3, 194);

const unsigned int serverPort = 5000;
const unsigned int localPort = 2390;

WiFiUDP Udp;

// =====================================
// CONFIGURATION CAPTEURS
// =====================================

const int PULSE_PIN = A0;

const int FORCE_PIN_1 = A1;
const int FORCE_PIN_2 = A2;
const int FORCE_PIN_3 = A3;

const int DHT_PIN = 2;

#define DHT_TYPE DHT11
DHT dht(DHT_PIN, DHT_TYPE);

// Dernière température valide
float temperature = 0;

// =====================================
// INTERVALLES
// =====================================

unsigned long previousDHTMillis = 0;
const unsigned long DHT_INTERVAL = 2000;

unsigned long previousSendMillis = 0;
const unsigned long SEND_INTERVAL = 500;

// =====================================
// CONNEXION WIFI
// =====================================

void connectWiFi() {

  Serial.println("Connexion WiFi...");

  while (WiFi.status() != WL_CONNECTED) {

    WiFi.begin(ssid, password);

    int attempts = 0;

    while (WiFi.status() != WL_CONNECTED && attempts < 20) {
      delay(500);
      Serial.print(".");
      attempts++;
    }

    if (WiFi.status() != WL_CONNECTED) {
      Serial.println("\nNouvelle tentative...");
      delay(2000);
    }
  }

  Serial.println("\nWiFi connecte !");

  Serial.print("IP Arduino : ");
  Serial.println(WiFi.localIP());

  Udp.stop();
  Udp.begin(localPort);
}

// =====================================
// ENVOI D'UNE MESURE EN JSON
// =====================================

void sendSensorData(String sensor, float value, String note) {

  // Construction du JSON
  String jsonData = "{";
  jsonData += "\"sensor\":\"" + sensor + "\",";
  jsonData += "\"value\":" + String(value, 1) + ",";
  jsonData += "\"note\":\"" + note + "\"";
  jsonData += "}";

  // Envoi UDP
  int packetStarted = Udp.beginPacket(serverIP, serverPort);

  if (packetStarted == 1) {

    Udp.print(jsonData);

    int result = Udp.endPacket();

    if (result == 1) {

      Serial.print("[UDP] Envoye : ");
      Serial.println(jsonData);

    } else {

      Serial.println("[UDP] Echec envoi !");

      Udp.stop();
      delay(100);
      Udp.begin(localPort);
    }

  } else {

    Serial.println("[UDP] Impossible de commencer le paquet");

  }
}

// =====================================
// SETUP
// =====================================

void setup() {

  Serial.begin(9600);

  // Configuration des broches
  pinMode(PULSE_PIN, INPUT);

  pinMode(FORCE_PIN_1, INPUT);
  pinMode(FORCE_PIN_2, INPUT);
  pinMode(FORCE_PIN_3, INPUT);

  // Initialisation DHT11
  dht.begin();

  Serial.println("Demarrage des capteurs...");

  // Connexion WiFi
  connectWiFi();

  Serial.println("Systeme pret !");
}

// =====================================
// LOOP
// =====================================

void loop() {

  // Reconnexion si le WiFi est perdu
  if (WiFi.status() != WL_CONNECTED) {
    connectWiFi();
  }

  // =====================================
  // LECTURE DES CAPTEURS ANALOGIQUES
  // =====================================

  int pulseValue = analogRead(PULSE_PIN);

  int forceValue1 = analogRead(FORCE_PIN_1);
  int forceValue2 = analogRead(FORCE_PIN_2);
  int forceValue3 = analogRead(FORCE_PIN_3);

  unsigned long currentMillis = millis();

  // =====================================
  // LECTURE TEMPERATURE DHT11
  // =====================================

  if (currentMillis - previousDHTMillis >= DHT_INTERVAL) {

    previousDHTMillis = currentMillis;

    float newTemperature = dht.readTemperature();

    if (!isnan(newTemperature)) {
      temperature = newTemperature;
    } else {
      Serial.println("[DHT11] Erreur de lecture");
    }
  }

  // =====================================
  // ENVOI DES DONNEES JSON
  // =====================================

  if (currentMillis - previousSendMillis >= SEND_INTERVAL) {

    previousSendMillis = currentMillis;

    Serial.println("\n--- ENVOI DES CAPTEURS ---");

    // Capteur de pouls
    sendSensorData(
      "Heartbeat",
      pulseValue,
      ""
    );

    // Capteur de force 1
    sendSensorData(
      "Force",
      forceValue1,
      "Sol"
    );

    // Capteur de force 2
    sendSensorData(
      "Force",
      forceValue2,
      "Mi_b"
    );

    // Capteur de force 3
    sendSensorData(
      "Force",
      forceValue3,
      "Si_b"
    );

    // Capteur de temperature
    sendSensorData(
      "Temperature",
      temperature,
      ""
    );

    Serial.println("--------------------------");
  }
}
