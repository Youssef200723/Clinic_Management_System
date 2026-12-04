package clinic.model;

public enum Channel {
    PHONE("Phone"), CLINIC("Clinic");
    private final String channel;

    Channel(String channel) {
        this.channel = channel;
    }

    public String getChannel() {
        return channel;
    }
}
