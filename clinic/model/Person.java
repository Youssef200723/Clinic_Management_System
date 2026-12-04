package clinic.model;

/** الكلاس الأب المجرد. الـ id بتولده SQLite، فمش في الـ constructor. */
public abstract class Person {
    private int id;          // 0 = لسه ما اتحفظش في الداتا بيز
    private String name;
    private String phone;

    public Person(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public int getId() { return id; }
    /** بتتنادى مرة واحدة من الـ Repository بعد ما SQLite تولد الـ id (D22). مش مرسومة في الرسمة لكن لازم. */
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
