package clinic.model;

public enum Channel {
    PHONE("Phone"),
    CLINIC("Clinic");
    private final String Channel;

    Channel(String channel) {
        Channel = channel;
    }

    public String getChannel() {
        return Channel;
    }
}