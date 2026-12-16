package clinic.repository;

import clinic.db.DatabaseManager;
import clinic.ds.DynamicArray;
import clinic.model.Patient;

import java.sql.SQLException;

/**
 * SQL for patients only. There is no search here: searching happens in memory over the BST.
 * Any database failure is turned into a RuntimeException with a clear message,
 * and the in-memory data is left untouched.
 */
public class PatientRepository {

    private static final String SELECT =
            "SELECT p.id, p.name, p.phone, t.age, t.contact_details, t.active"
          + " FROM patients t JOIN persons p ON p.id = t.id";

    private final DatabaseManager db;

    public PatientRepository(DatabaseManager db) { this.db = db; }

    /**
     * Saves a new patient. The database generates the id and it is set on the patient.
     * The person row and the patient row are saved together, or not at all.
     */
    public void save(Patient patient) {
        requireNotNull(patient);            // before begin(), so no transaction is left open
        try {
            db.begin();
            try {
                int id = db.insertPerson(patient.getName(), patient.getPhone());
                db.execute("INSERT INTO patients(id, age, contact_details, active) VALUES (?, ?, ?, ?)",
                        id, patient.getAge(), patient.getContactDetails(), patient.isActive());
                db.commit();
                patient.setId(id);          // only after the commit succeeded
            } catch (SQLException e) {
                db.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to save the patient: " + e.getMessage(), e);
        }
    }

    /** Updates the name, phone, age and contact details. Fails if the patient does not exist. */
    public void update(Patient patient) {
        requireNotNull(patient);            // before begin(), so no transaction is left open
        try {
            db.begin();
            try {
                int a = db.execute("UPDATE persons SET name = ?, phone = ? WHERE id = ?",
                        patient.getName(), patient.getPhone(), patient.getId());
                int b = db.execute("UPDATE patients SET age = ?, contact_details = ? WHERE id = ?",
                        patient.getAge(), patient.getContactDetails(), patient.getId());
                if (a == 0 || b == 0) throw new SQLException("Patient " + patient.getId() + " does not exist");
                db.commit();
            } catch (SQLException e) {
                db.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to update the patient: " + e.getMessage(), e);
        }
    }

    /**
     * Deactivates the patient (active = 0). Nothing is deleted.
     * Cancelling bookings and refunds is the Service's job.
     */
    public void deactivate(int patientId) {
        try {
            if (db.execute("UPDATE patients SET active = 0 WHERE id = ?", patientId) == 0)
                throw new SQLException("Patient " + patientId + " does not exist");
        } catch (SQLException e) {
            throw new RuntimeException("Unable to deactivate the patient: " + e.getMessage(), e);
        }
    }

    /** All patients, inactive ones included (for reports). The Service fills the BST with them at startup. */
    public DynamicArray<Patient> loadAll() {
        try {
            return db.query(SELECT + " ORDER BY p.id", PatientRepository::map);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to load the patients: " + e.getMessage(), e);
        }
    }

    /** One patient, or null if there is no such id. */
    public Patient findById(int id) {
        try {
            DynamicArray<Patient> r = db.query(SELECT + " WHERE p.id = ?", PatientRepository::map, id);
            return r.size() == 0 ? null : r.get(0);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to read the patient: " + e.getMessage(), e);
        }
    }

    private static void requireNotNull(Patient patient) {
        if (patient == null) throw new IllegalArgumentException("patient must not be null");
    }

    private static Patient map(java.sql.ResultSet r) throws SQLException {
        Patient p = new Patient(r.getString("name"), r.getString("phone"),
                r.getInt("age"), r.getString("contact_details"));
        p.setId(r.getInt("id"));
        p.setActive(r.getInt("active") == 1);
        return p;
    }
}
