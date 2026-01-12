#include <Wire.h>
#include <Adafruit_TSL2561_U.h>
#include <WiFi.h>
#include <PubSubClient.h>
#include <HTTPClient.h>
#include "DHT.h"

// ================= WIFI =================
const char* ssid = "jajaja";
const char* password = "1234567899";

// ================= MQTT =================
const char* mqtt_server = "broker.hivemq.com";
const char* mqtt_topic  = "greenhouse/luxmap";

// ================= HTTP MYSQL =================
const char* serverName = "http://10.139.54.1/save_data.php";

// ================= OBJECT =================
WiFiClient espClient;
PubSubClient client(espClient);

// ================= DHT =================
#define DHTPIN 4
#define DHTTYPE DHT22
DHT dht(DHTPIN, DHTTYPE);

// ================= TCA9548A =================
#define TCA_ADDR 0x70

// ================= TSL2561 =================
Adafruit_TSL2561_Unified tsl(TSL2561_ADDR_FLOAT, 12345);

// ================= TIMER =================
unsigned long lastRead = 0;
const unsigned long interval = 5000;

// ================= TCA SELECT =================
void tcaSelect(uint8_t channel) {
  Wire.beginTransmission(TCA_ADDR);
  Wire.write(1 << channel);
  Wire.endTransmission();
}

// ================= INIT SEMUA TSL =================
void initTSL() {
  Serial.println("🔧 Init TSL2561 semua channel...");

  for (uint8_t i = 0; i < 4; i++) {
    tcaSelect(i);
    delay(150);   // WAJIB (power settle)

    if (tsl.begin()) {
      tsl.enableAutoRange(true);
      tsl.setIntegrationTime(TSL2561_INTEGRATIONTIME_13MS);
      Serial.print("✅ TSL2561 OK di channel ");
      Serial.println(i);
    } else {
      Serial.print("❌ TSL2561 GAGAL di channel ");
      Serial.println(i);
    }
  }
}

// ================= WIFI =================
void setupWiFi() {
  Serial.print("📡 Connecting WiFi");
  WiFi.begin(ssid, password);

  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }

  Serial.println("\n✅ WiFi connected");
  Serial.println(WiFi.localIP());
}

// ================= MQTT =================
void reconnectMQTT() {
  while (!client.connected()) {
    Serial.print("🔄 MQTT connecting...");
    if (client.connect("ESP32_GREENHOUSE")) {
      Serial.println(" OK");
    } else {
      Serial.print(" FAIL rc=");
      Serial.println(client.state());
      delay(3000);
    }
  }
}

// ================= BACA LUX =================
uint32_t bacaLux(uint8_t channel) {
  tcaSelect(channel);
  delay(10);

  sensors_event_t event;
  tsl.getEvent(&event);

  return event.light ? event.light : 0;
}

// ================= HTTP MYSQL =================
void kirimKeMySQL(uint32_t s1, uint32_t s2, uint32_t s3, uint32_t s4, float suhu) {
  if (WiFi.status() != WL_CONNECTED) return;

  HTTPClient http;
  http.begin(serverName);
  http.addHeader("Content-Type", "application/x-www-form-urlencoded");

  String postData =
    "sensor1=" + String(s1) +
    "&sensor2=" + String(s2) +
    "&sensor3=" + String(s3) +
    "&sensor4=" + String(s4) +
    "&suhu="    + String(suhu);

  int httpCode = http.POST(postData);
  Serial.print("📦 HTTP Response: ");
  Serial.println(httpCode);

  http.end();
}

// ================= SETUP =================
void setup() {
  Serial.begin(115200);
  delay(2000);
  Serial.println("\n🚀 ESP32 START");

  Wire.begin(21, 22);
  dht.begin();

  delay(2000);     // ⬅️ PENTING: stabilkan power sensor
  initTSL();       // ⬅️ FIX UTAMA

  setupWiFi();
  client.setServer(mqtt_server, 1883);
}

// ================= LOOP =================
void loop() {
  if (!client.connected()) reconnectMQTT();
  client.loop();

  if (millis() - lastRead < interval) return;
  lastRead = millis();

  float suhu = dht.readTemperature();
  if (isnan(suhu)) {
    Serial.println("⚠ DHT22 gagal dibaca");
    return;
  }

  uint32_t s1 = bacaLux(0);
  uint32_t s2 = bacaLux(1);
  uint32_t s3 = bacaLux(2);
  uint32_t s4 = bacaLux(3);

  // ===== MQTT (TIDAK DIUBAH) =====
  char payload[128];
  snprintf(payload, sizeof(payload),
           "{\"sensor1\":%lu,\"sensor2\":%lu,\"sensor3\":%lu,\"sensor4\":%lu,\"suhu\":%.2f}",
           s1, s2, s3, s4, suhu);

  client.publish(mqtt_topic, payload);
  Serial.print("📤 MQTT: ");
  Serial.println(payload);

  // ===== HTTP (TIDAK DIUBAH) =====
  kirimKeMySQL(s1, s2, s3, s4, suhu);
}
