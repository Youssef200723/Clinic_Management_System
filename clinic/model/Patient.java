package clinic.model;

public class Patient extends Person {
    private int age;
    private String contactDetails;
    private boolean active = true;

    public Patient(String name, String phone, int age, String contactDetails) {
        super(name, phone);
        this.age = age;
        this.contactDetails = contactDetails;
    }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getContactDetails() { return contactDetails; }
    public void setContactDetails(String contactDetails) { this.contactDetails = contactDetails; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    /** تعدل بيانات التواصل فقط (الرسمة: updateContact(details)). */
    public void updateContact(String details) {
        this.contactDetails = details;
    }
}
