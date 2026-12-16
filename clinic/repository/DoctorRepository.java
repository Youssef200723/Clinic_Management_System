
package clinic.repository;

import clinic.db.DatabaseManager;
import clinic.ds.ClinicSet;
import clinic.ds.DynamicArray;
import clinic.model.Doctor;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;

import clinic.ds.ClinicSet;
import clinic.ds.DynamicArray;
import clinic.model.Doctor;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;

public class DoctorRepository {

    private final DatabaseManager db;
    private static final String SELECT_DOCTORS =
            "SELECT p.id, p.name, p.phone, d.specialty, " +
                    "d.available_from, d.available_to, d.daily_capacity, d.fee_piasters " +
                    "FROM doctors d JOIN persons p ON p.id = d.id " +
                    "ORDER BY p.id";

    private static final String SELECT_WORK_DAYS =
            "SELECT doctor_id, day " +
                    "FROM doctor_work_days " +
                    "ORDER BY doctor_id";

    public DoctorRepository(DatabaseManager db) {
        this.db = db;
    }
    private static Doctor mapDoctor(ResultSet r) throws SQLException {
        int id = r.getInt("id");
        String specialty = r.getString("specialty");
        LocalTime availableFrom = LocalTime.parse(r.getString("available_from"));
        LocalTime availableTo = LocalTime.parse(r.getString("available_to"));
        String name = r.getString("name");
        int dailyCapacity = r.getInt("daily_capacity");
        BigDecimal fee = BigDecimal.valueOf(r.getLong("fee_piasters"), 2);
        String phone = r.getString("phone");

        ClinicSet<DayOfWeek> workDays=new ClinicSet<>();
        Doctor doctor = new Doctor(name, phone, specialty, workDays,dailyCapacity, fee);
        doctor.setId(id);
        doctor.setAvailableFrom(availableFrom);
        doctor.setAvailableTo(availableTo);
        return doctor;
    }
    private static void requireNotNull(Doctor doctor) {
        if (doctor == null)
            throw new IllegalArgumentException("doctor must not be null");
    }

    public void saveDoctor(Doctor doctor) {
        requireNotNull(doctor);
        try {


            if (doctor.getFee() == null || doctor.getFee().scale() > 2) {
                throw new IllegalArgumentException("Invalid doctor fee");
            }
            if (doctor.getWorkDays() == null) {
                throw new IllegalArgumentException("Doctor work days must not be null");
            }
            long feePiasters = doctor.getFee().movePointRight(2).longValueExact();
            db.begin();

            try {
                int idDoctor = db.insertPerson(doctor.getName(), doctor.getPhone());// Save person
                db.execute(
                        "INSERT INTO doctors(id, specialty, available_from, available_to, daily_capacity, fee_piasters) VALUES (?, ?, ?, ?, ?, ?)", idDoctor, doctor.getSpecialty(), doctor.getAvailableFrom(), doctor.getAvailableTo(), doctor.getDailyCapacity(), feePiasters); // Save doctor details

                for (DayOfWeek day : DayOfWeek.values()) {
                    if (doctor.getWorkDays().contains(day)) {
                        db.execute("INSERT INTO doctor_work_days(doctor_id, day) VALUES (?, ?)", idDoctor, day.name());
                    }
                } // Save work days
                db.commit();
                doctor.setId(idDoctor);

            } catch (SQLException | RuntimeException e) {
                try {
                    db.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Unable to save the doctor: " + e.getMessage(), e
            );
        }
    }

    public void updateDoctor(Doctor doctor) {
        requireNotNull(doctor);
        try {


            if (doctor.getFee() == null || doctor.getFee().scale() > 2) {
                throw new IllegalArgumentException("Invalid doctor fee");
            }
            if (doctor.getWorkDays() == null) {
                throw new IllegalArgumentException("Doctor work days must not be null");
            }
            long feePiasters = doctor.getFee().movePointRight(2).longValueExact();
            db.begin();
            try {


                int personsUpdated = db.execute(
                        "UPDATE persons SET name = ?, phone = ? WHERE id = ?",
                        doctor.getName(), doctor.getPhone(), doctor.getId()
                );
                int doctorsUpdated = db.execute("UPDATE doctors SET specialty = ?, available_from = ?, available_to = ?, daily_capacity = ?, fee_piasters = ? WHERE id = ?",
                        doctor.getSpecialty(), doctor.getAvailableFrom(), doctor.getAvailableTo(), doctor.getDailyCapacity(), feePiasters, doctor.getId()
                );

                if (personsUpdated == 0 || doctorsUpdated == 0) {
                    throw new SQLException("Doctor " + doctor.getName() + " does not exist");
                }
                db.execute("DELETE FROM doctor_work_days WHERE doctor_id = ?", doctor.getId());
                for (DayOfWeek day : DayOfWeek.values()) {
                    if (doctor.getWorkDays().contains(day)) {
                        db.execute("INSERT INTO doctor_work_days(doctor_id, day) VALUES (?, ?)", doctor.getId(), day.name());
                    }
                }
                db.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    db.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Unable to update the doctor: " + e.getMessage(), e
            );
        }
    }
    



}
