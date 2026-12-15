package clinic.repository;

import clinic.db.DatabaseManager;
import clinic.ds.DynamicArray;
import clinic.model.Patient;

import java.sql.SQLException;

/**
 * SQL بتاع المرضى بس. مفيش بحث هنا: البحث بيحصل في الذاكرة فوق الـ BST.
 * أي فشل في الداتابيز بيتحول لـ RuntimeException برسالة واضحة، والذاكرة بتفضل زي ما هي.
 */
public class PatientRepository {

    private static final String SELECT =
            "SELECT p.id, p.name, p.phone, t.age, t.contact_details, t.active"
          + " FROM patients t JOIN persons p ON p.id = t.id";

    private final DatabaseManager db;

    public PatientRepository(DatabaseManager db) { this.db = db; }

    /** يحفظ مريض جديد، والداتابيز تولد الـ id وبيتحط في المريض. الشخص والمريض بيتحفظوا مع بعض أو ولا واحد. */
    public void save(Patient patient) {
        try {
          
            db.begin();
            try {
                int id = db.insertPerson(patient.getName(), patient.getPhone());
                db.execute("INSERT INTO patients(id, age, contact_details, active) VALUES (?, ?, ?, ?)",
                        id, patient.getAge(), patient.getContactDetails(), patient.isActive());
                db.commit();
                patient.setId(id);          // بعد النجاح بس
            } catch (SQLException e) {
                db.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to save the patient: " + e.getMessage(), e);
        }
    }

    /** يعدل الاسم والتليفون والسن وبيانات التواصل. */
    public void update(Patient patient) {
        try {
            db.begin();
            try {
                int a = db.execute("UPDATE persons SET name = ?, phone = ? WHERE id = ?",
                        patient.getName(), patient.getPhone(), patient.getId());
                int b = db.execute("UPDATE patients SET age = ?, contact_details = ? WHERE id = ?",
                        patient.getAge(), patient.getContactDetails(), patient.getId());
                if (a == 0 || b == 0) throw new SQLException("Patient number " + patient.getId() + "Not available ");
                db.commit();
            } catch (SQLException e) {
                db.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to modify the patient: " + e.getMessage(), e);
        }
    }

    /** يعطل المريض (active = 0). مبيمسحش حاجة، والحجوزات والفلوس شغل الـ Service. */
    public void deactivate(int patientId) {
        try {
            if (db.execute("UPDATE patients SET active = 0 WHERE id = ?", patientId) == 0)
                throw new SQLException("Patient number " + patientId + " Not available");
        } catch (SQLException e) {
            throw new RuntimeException("Unable to disable the patient: " + e.getMessage(), e);
        }
    }

    /** كل المرضى (المعطلين كمان، عشان التقارير). الـ Service تملا بيهم الـ BST عند التشغيل. */
    public DynamicArray<Patient> loadAll() {
        try {
            return db.query(SELECT + " ORDER BY p.id", PatientRepository::map);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to load patients: " + e.getMessage(), e);
        }
    }

    /** مريض واحد، أو null لو مش موجود. */
    public Patient findById(int id) {
        try {
            DynamicArray<Patient> r = db.query(SELECT + " WHERE p.id = ?", PatientRepository::map, id);
            return r.size() == 0 ? null : r.get(0);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to read the patient: " + e.getMessage(), e);
        }
    }

    private static Patient map(java.sql.ResultSet r) throws SQLException {
        Patient patient = new Patient(r.getString("name"), r.getString("phone"),
                r.getInt("age"), r.getString("contact_details"));
        patient.setId(r.getInt("id"));
        patient.setActive(r.getInt("active") == 1);
        return patient;
    }
}
