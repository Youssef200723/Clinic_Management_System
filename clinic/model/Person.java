package clinic.model;

/** شخص في النظام: الأب لكل من Patient و Employee. */
public class Person {
    /** رقم تعريف فريد. */
    private int id;
    /** الاسم الكامل. */
    private String name;
    /** رقم الموبايل. */
    private String phone;

    /** constructor فاضي (لازم عشان TestPerson تعمل extends). */
    public Person() { }

    /** @param id الرقم @param name الاسم */
    public Person(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Person) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() { return getClass().getSimpleName() + "#" + id + " " + name; }
}
