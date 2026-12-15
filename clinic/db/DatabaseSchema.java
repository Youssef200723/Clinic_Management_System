package clinic.db;

import java.sql.SQLException;

/** أوامر إنشاء الجداول (نفس schema.sql). */
public class DatabaseSchema {
    private static final String[] STATEMENTS = {
        "CREATE TABLE IF NOT EXISTS persons (\n" +
        "    id    INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
        "    name  TEXT NOT NULL CHECK (length(trim(name)) > 0),\n" +
        "    phone TEXT NOT NULL\n" +
        ")\n",

        "CREATE TABLE IF NOT EXISTS patients (\n" +
        "    id              INTEGER PRIMARY KEY REFERENCES persons(id),\n" +
        "    age             INTEGER NOT NULL CHECK (age BETWEEN 0 AND 150),\n" +
        "    contact_details TEXT,\n" +
        "    active          INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0,1))\n" +
        ")\n",

        "CREATE TABLE IF NOT EXISTS doctors (\n" +
        "    id             INTEGER PRIMARY KEY REFERENCES persons(id),\n" +
        "    specialty      TEXT    NOT NULL,\n" +
        "    available_from TEXT    NOT NULL,\n" +
        "    available_to   TEXT    NOT NULL,\n" +
        "    daily_capacity INTEGER NOT NULL CHECK (daily_capacity > 0),\n" +
        "    fee_piasters   INTEGER NOT NULL CHECK (fee_piasters >= 0),\n" +
        "    CHECK (available_from < available_to),\n" +
        "    CHECK (available_from GLOB '[0-2][0-9]:[0-5][0-9]' AND available_to GLOB '[0-2][0-9]:[0-5][0-9]')\n" +
        ")\n",

        "CREATE TABLE IF NOT EXISTS doctor_work_days (\n" +
        "    doctor_id INTEGER NOT NULL REFERENCES doctors(id) ON DELETE CASCADE,\n" +
        "    day       TEXT    NOT NULL CHECK (day IN\n" +
        "        ('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY')),\n" +
        "    PRIMARY KEY (doctor_id, day)\n" +
        ")\n",

        "CREATE TABLE IF NOT EXISTS employees (\n" +
        "    id            INTEGER PRIMARY KEY REFERENCES persons(id),\n" +
        "    username      TEXT    NOT NULL UNIQUE COLLATE NOCASE,\n" +
        "    password_hash TEXT    NOT NULL,\n" +
        "    role          TEXT    NOT NULL CHECK (role IN ('OWNER','RECEPTIONIST')),\n" +
        "    active        INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0,1))\n" +
        ")\n",

        "CREATE TABLE IF NOT EXISTS appointments (\n" +
        "    appointment_id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
        "    patient_id     INTEGER NOT NULL REFERENCES patients(id),\n" +
        "    doctor_id      INTEGER NOT NULL REFERENCES doctors(id),\n" +
        "    date           TEXT    NOT NULL,\n" +
        "    time           TEXT    NOT NULL,\n" +
        "    channel        TEXT    NOT NULL CHECK (channel IN ('PHONE','CLINIC')),\n" +
        "    status         TEXT    NOT NULL CHECK (status IN\n" +
        "        ('BOOKED','CHECKED_IN','IN_CONSULTATION','COMPLETED','CANCELLED','SKIPPED')),\n" +
        "    queue_number   INTEGER CHECK (queue_number > 0),\n" +
        "    queue_position INTEGER,\n" +
        "    check_in_time  TEXT,\n" +
        "    consult_start  TEXT,\n" +
        "    consult_end    TEXT,\n" +
        "    cancelled_at   TEXT,\n" +
        "    CHECK (date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'),\n" +
        "    CHECK (time GLOB '[0-2][0-9]:[0-5][0-9]'),\n" +
        "    CHECK (check_in_time IS NULL OR check_in_time GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),\n" +
        "    CHECK (consult_start IS NULL OR consult_start GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),\n" +
        "    CHECK (consult_end   IS NULL OR consult_end   GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),\n" +
        "    CHECK (cancelled_at  IS NULL OR cancelled_at  GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),\n" +
        "    CHECK ((status = 'CANCELLED') = (cancelled_at IS NOT NULL)),\n" +
        "    CHECK (status <> 'BOOKED' OR queue_number IS NULL),\n" +
        "    CHECK (status NOT IN ('CHECKED_IN','IN_CONSULTATION','COMPLETED','SKIPPED') OR queue_number IS NOT NULL),\n" +
        "    CHECK ((status = 'COMPLETED') = (consult_end IS NOT NULL)),\n" +
        "    CHECK (consult_end IS NULL OR (consult_start IS NOT NULL AND consult_end >= consult_start))\n" +
        ")\n",

        "CREATE UNIQUE INDEX IF NOT EXISTS ux_appt_active\n" +
        "    ON appointments(patient_id, doctor_id, date) WHERE status <> 'CANCELLED'\n",

        "CREATE UNIQUE INDEX IF NOT EXISTS ux_appt_queue_number\n" +
        "    ON appointments(doctor_id, date, queue_number) WHERE queue_number IS NOT NULL\n",

        "CREATE INDEX IF NOT EXISTS ix_appt_doctor_date ON appointments(doctor_id, date)\n",

        "CREATE INDEX IF NOT EXISTS ix_appt_patient ON appointments(patient_id)\n",

        "CREATE TABLE IF NOT EXISTS payments (\n" +
        "    payment_id      INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
        "    appointment_id  INTEGER NOT NULL REFERENCES appointments(appointment_id),\n" +
        "    amount_piasters INTEGER NOT NULL CHECK (amount_piasters > 0),\n" +
        "    type            TEXT    NOT NULL CHECK (type IN ('PAYMENT','REFUND_DUE','REFUND')),\n" +
        "    at              TEXT    NOT NULL,\n" +
        "    by_employee     INTEGER NOT NULL REFERENCES employees(id),\n" +
        "    note            TEXT,\n" +
        "    CHECK (at GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]')\n" +
        ")\n",

        "CREATE INDEX IF NOT EXISTS ix_payments_appt ON payments(appointment_id)\n",

        "CREATE TABLE IF NOT EXISTS attendance_records (\n" +
        "    record_id    INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
        "    employee_id  INTEGER NOT NULL REFERENCES employees(id),\n" +
        "    login_time   TEXT    NOT NULL,\n" +
        "    logout_time  TEXT,\n" +
        "    shift_hours  INTEGER NOT NULL CHECK (shift_hours > 0),\n" +
        "    late_minutes INTEGER NOT NULL DEFAULT 0 CHECK (late_minutes >= 0),\n" +
        "    status       TEXT    NOT NULL CHECK (status IN ('OPEN','CLOSED')),\n" +
        "    CHECK (login_time GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),\n" +
        "    CHECK (logout_time IS NULL OR logout_time GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),\n" +
        "    CHECK ((status = 'OPEN') = (logout_time IS NULL)),\n" +
        "    CHECK (logout_time IS NULL OR logout_time >= login_time)\n" +
        ")\n",

        "CREATE UNIQUE INDEX IF NOT EXISTS ux_attendance_open\n" +
        "    ON attendance_records(employee_id) WHERE status = 'OPEN'\n",

        "CREATE TABLE IF NOT EXISTS leave_requests (\n" +
        "    leave_id    INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
        "    employee_id INTEGER NOT NULL REFERENCES employees(id),\n" +
        "    from_date   TEXT    NOT NULL,\n" +
        "    to_date     TEXT    NOT NULL,\n" +
        "    approved    INTEGER NOT NULL DEFAULT 0 CHECK (approved IN (0,1)),\n" +
        "    approved_by INTEGER REFERENCES employees(id),\n" +
        "    CHECK (from_date <= to_date),\n" +
        "    CHECK ((approved = 0) = (approved_by IS NULL)),\n" +
        "    CHECK (from_date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]' AND to_date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]')\n" +
        ")\n",

        "CREATE TABLE IF NOT EXISTS waiting_list (\n" +
        "    entry_id      INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
        "    patient_id    INTEGER NOT NULL REFERENCES patients(id),\n" +
        "    doctor_id     INTEGER NOT NULL REFERENCES doctors(id),\n" +
        "    date          TEXT    NOT NULL,\n" +
        "    waiting_number INTEGER NOT NULL CHECK (waiting_number > 0),\n" +
        "    registered_at TEXT    NOT NULL,\n" +
        "    status        TEXT    NOT NULL DEFAULT 'WAITING'\n" +
        "                  CHECK (status IN ('WAITING','CONFIRMED','DECLINED','EXPIRED')),\n" +
        "    CHECK (date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'),\n" +
        "    CHECK (registered_at GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]')\n" +
        ")\n",

        "CREATE UNIQUE INDEX IF NOT EXISTS ux_waiting_number\n" +
        "    ON waiting_list(doctor_id, date, waiting_number)\n",

        "CREATE UNIQUE INDEX IF NOT EXISTS ux_waiting_active\n" +
        "    ON waiting_list(patient_id, doctor_id, date) WHERE status = 'WAITING'\n",

        "CREATE TABLE IF NOT EXISTS clinic_settings (\n" +
        "    id            INTEGER PRIMARY KEY CHECK (id = 1),\n" +
        "    grace_minutes INTEGER NOT NULL CHECK (grace_minutes >= 0),\n" +
        "    shift_hours   INTEGER NOT NULL CHECK (shift_hours > 0),\n" +
        "    shift_start   TEXT    NOT NULL CHECK (shift_start GLOB '[0-2][0-9]:[0-5][0-9]')\n" +
        ")\n",

        "INSERT OR IGNORE INTO clinic_settings VALUES (1, 10, 8, '09:00')\n",

        "CREATE TRIGGER IF NOT EXISTS no_delete_appointments BEFORE DELETE ON appointments\n" +
        "BEGIN SELECT RAISE(ABORT, 'appointments are never deleted'); END\n",

        "CREATE TRIGGER IF NOT EXISTS no_delete_payments BEFORE DELETE ON payments\n" +
        "BEGIN SELECT RAISE(ABORT, 'payments are never deleted'); END\n",

        "CREATE TRIGGER IF NOT EXISTS one_role_patient BEFORE INSERT ON patients\n" +
        "WHEN EXISTS (SELECT 1 FROM doctors WHERE id = NEW.id) OR EXISTS (SELECT 1 FROM employees WHERE id = NEW.id)\n" +
        "BEGIN SELECT RAISE(ABORT, 'person already has another role'); END\n",

        "CREATE TRIGGER IF NOT EXISTS one_role_doctor BEFORE INSERT ON doctors\n" +
        "WHEN EXISTS (SELECT 1 FROM patients WHERE id = NEW.id) OR EXISTS (SELECT 1 FROM employees WHERE id = NEW.id)\n" +
        "BEGIN SELECT RAISE(ABORT, 'person already has another role'); END\n",

        "CREATE TRIGGER IF NOT EXISTS one_role_employee BEFORE INSERT ON employees\n" +
        "WHEN EXISTS (SELECT 1 FROM patients WHERE id = NEW.id) OR EXISTS (SELECT 1 FROM doctors WHERE id = NEW.id)\n" +
        "BEGIN SELECT RAISE(ABORT, 'person already has another role'); END\n",

        "CREATE TRIGGER IF NOT EXISTS capacity_on_insert BEFORE INSERT ON appointments\n" +
        "WHEN NEW.status <> 'CANCELLED'\n" +
        "BEGIN\n" +
        "    SELECT RAISE(ABORT, 'doctor daily capacity reached')\n" +
        "    WHERE (SELECT COUNT(*) FROM appointments\n" +
        "           WHERE doctor_id = NEW.doctor_id AND date = NEW.date AND status <> 'CANCELLED')\n" +
        "          >= (SELECT daily_capacity FROM doctors WHERE id = NEW.doctor_id);\n" +
        "END\n",

        "CREATE TRIGGER IF NOT EXISTS capacity_on_update BEFORE UPDATE OF doctor_id, date, status ON appointments\n" +
        "WHEN NEW.status <> 'CANCELLED'\n" +
        "     AND (OLD.status = 'CANCELLED' OR OLD.doctor_id <> NEW.doctor_id OR OLD.date <> NEW.date)\n" +
        "BEGIN\n" +
        "    SELECT RAISE(ABORT, 'doctor daily capacity reached')\n" +
        "    WHERE (SELECT COUNT(*) FROM appointments\n" +
        "           WHERE doctor_id = NEW.doctor_id AND date = NEW.date AND status <> 'CANCELLED'\n" +
        "             AND appointment_id <> NEW.appointment_id)\n" +
        "          >= (SELECT daily_capacity FROM doctors WHERE id = NEW.doctor_id);\n" +
        "END\n",

        "CREATE TRIGGER IF NOT EXISTS refund_limit BEFORE INSERT ON payments\n" +
        "WHEN NEW.type <> 'PAYMENT'\n" +
        "BEGIN\n" +
        "    SELECT RAISE(ABORT, 'refund exceeds the paid amount')\n" +
        "    WHERE NEW.amount_piasters\n" +
        "          + COALESCE((SELECT SUM(amount_piasters) FROM payments\n" +
        "                      WHERE appointment_id = NEW.appointment_id AND type = NEW.type), 0)\n" +
        "          > COALESCE((SELECT SUM(amount_piasters) FROM payments\n" +
        "                      WHERE appointment_id = NEW.appointment_id AND type = 'PAYMENT'), 0);\n" +
        "END\n",

        "CREATE TRIGGER IF NOT EXISTS payments_immutable\n" +
        "BEFORE UPDATE OF appointment_id, amount_piasters, type, at, by_employee ON payments\n" +
        "BEGIN SELECT RAISE(ABORT, 'payments cannot be changed, add a new transaction'); END\n",

        "CREATE TRIGGER IF NOT EXISTS no_delete_settings BEFORE DELETE ON clinic_settings\n" +
        "BEGIN SELECT RAISE(ABORT, 'settings row cannot be deleted'); END\n"
    };

    private final DatabaseManager db;

    public DatabaseSchema(DatabaseManager db) { this.db = db; }

    public void createTables() throws SQLException {
        for (String sql : STATEMENTS) db.execute(sql);
    }
}
