
package clinic.repository;

import clinic.db.DatabaseManager;
import clinic.ds.ClinicSet;
import clinic.ds.DynamicArray;
import clinic.model.Doctor;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;

public class DoctorRepository {

    private final DatabaseManager db;

    public DoctorRepository(DatabaseManager db) {
        this.db = db;
    }
    private static void requireNotNull(Doctor doctor) {
        if (doctor == null)
            throw new IllegalArgumentException("doctor must not be null");
    }
    public void save(Doctor doctor) {
        requireNotNull(doctor);
      try {


          if (doctor.getFee() == null || doctor.getFee().scale() > 2) {
              throw new IllegalArgumentException("Invalid doctor fee");
          } if (doctor.getWorkDays() == null) {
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
              } catch (SQLException rollbackException) {e.addSuppressed(rollbackException);}
              throw e;
          }

      } catch (SQLException e) {
          throw new RuntimeException(
                  "Unable to save the doctor: " + e.getMessage(), e
          );
      }
    }

   

}
