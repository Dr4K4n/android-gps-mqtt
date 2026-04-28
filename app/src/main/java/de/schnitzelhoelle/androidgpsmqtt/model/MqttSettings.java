package de.schnitzelhoelle.androidgpsmqtt.model;

/**
 * Model class for MQTT broker settings and app configuration.
 * TDD: Settings model defined before UI implementation.
 */
public class MqttSettings {

    // MQTT Broker settings
    private String host;
    private int port;
    private String topic;
    private String username;
    private String password;
    
    // App configuration
    private int gpsIntervalSeconds;      // GPS update interval in seconds
    private int mqttCheckIntervalSeconds; // MQTT check interval in seconds

    public MqttSettings() {
        this.host = "";
        this.port = 1883;
        this.topic = "location/updates";
        this.username = "";
        this.password = "";
        this.gpsIntervalSeconds = 5;         // Default 5 seconds
        this.mqttCheckIntervalSeconds = 30;  // Default 30 seconds
    }

    public MqttSettings(String host, int port, String topic, String username, String password) {
        this.host = host;
        this.port = port;
        this.topic = topic;
        this.username = username;
        this.password = password;
        this.gpsIntervalSeconds = 5;
        this.mqttCheckIntervalSeconds = 30;
    }

    // MQTT Broker getters and setters
    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // App configuration getters and setters
    public int getGpsIntervalSeconds() {
        return gpsIntervalSeconds;
    }

    public void setGpsIntervalSeconds(int gpsIntervalSeconds) {
        this.gpsIntervalSeconds = gpsIntervalSeconds;
    }

    public int getMqttCheckIntervalSeconds() {
        return mqttCheckIntervalSeconds;
    }

    public void setMqttCheckIntervalSeconds(int mqttCheckIntervalSeconds) {
        this.mqttCheckIntervalSeconds = mqttCheckIntervalSeconds;
    }

    /**
     * Check if the MQTT settings are valid for connection.
     */
    public boolean isValid() {
        return host != null && !host.isEmpty() && port > 0 && port <= 65535 && topic != null && !topic.isEmpty();
    }

    @Override
    public String toString() {
        return String.format("MqttSettings{host='%s', port=%d, topic='%s', gpsInterval=%ds, mqttInterval=%ds}",
            host, port, topic, gpsIntervalSeconds, mqttCheckIntervalSeconds);
    }
}
