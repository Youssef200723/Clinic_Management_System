package clinic.model;

public class Patient extends Person {
    private int age;
    private String contactDetails;

    // Constructor for new Patient (DB will generate ID)
    public Patient(String name, String phone, int age, String contactDetails) {
        super(name, phone);
        this.age = age;
        this.contactDetails = contactDetails;
    }

    // Constructor for existing Patient from DB
    public Patient(int id, String name, String phone, int age, String contactDetails) {
        super(id, name, phone);
        this.age = age;
        this.contactDetails = contactDetails;
    }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getContactDetails() { return contactDetails; }

    public void updateContact(String phone, String details) {
        setPhone(phone);
        this.contactDetails = details;
    }
}