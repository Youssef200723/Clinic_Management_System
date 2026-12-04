package clinic.model;

public enum Role {
    OWNER("Owner"), RECEPTIONIST("Receptionist");
    private final String role;

    Role(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }

}
