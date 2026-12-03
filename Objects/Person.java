package Objects;

public abstract class Person {
    private int id;
    private String name;
    private String phone;

    // Constructor for NEW objects (id generated later by DB)
    public Person(String name, String phone) {
        setName(name);
        setPhone(phone);
        // id remains default (0 or -1) until DB assigns it
    }

    // Constructor for EXISTING objects loaded from DB (D22)
    public Person(int id, String name, String phone) {
        this.id = id;
        setName(name);
        setPhone(phone);
    }

    public int getId() {
        return id;
    }

    // No public setId as per D22 / PDF.

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        // Add validation if needed, e.g., not null
        this.phone = phone;
    }
}