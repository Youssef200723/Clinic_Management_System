-- Clinic Appointment System - SQLite schema
-- مهم: لازم تتنفذ مع كل اتصال جديد، وإلا الـ FOREIGN KEY مش هتشتغل
PRAGMA foreign_keys = ON;

-- التواريخ: TEXT بصيغة ISO (LocalDate.toString)، التاريخ والوقت: 2026-12-08T09:05
-- الفلوس: INTEGER بالقروش (BigDecimal.movePointRight(2).longValueExact())
-- الـ enums: بتتخزن بـ name() مش بالـ label

CREATE TABLE IF NOT EXISTS patients (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    name            TEXT    NOT NULL CHECK (length(trim(name)) > 0),
    phone           TEXT    NOT NULL,                       -- مش فريد (D5)
    age             INTEGER NOT NULL CHECK (age BETWEEN 0 AND 150),
    contact_details TEXT,
    active          INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0,1))
);

CREATE TABLE IF NOT EXISTS doctors (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    name           TEXT    NOT NULL CHECK (length(trim(name)) > 0),
    phone          TEXT    NOT NULL,
    specialty      TEXT    NOT NULL,
    available_from TEXT    NOT NULL,                        -- HH:MM
    available_to   TEXT    NOT NULL,
    daily_capacity INTEGER NOT NULL CHECK (daily_capacity > 0),
    fee_piasters   INTEGER NOT NULL CHECK (fee_piasters >= 0),
    CHECK (available_from < available_to)
);

CREATE TABLE IF NOT EXISTS doctor_work_days (
    doctor_id INTEGER NOT NULL REFERENCES doctors(id) ON DELETE CASCADE,
    day       TEXT    NOT NULL CHECK (day IN
        ('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY')),
    PRIMARY KEY (doctor_id, day)
);

CREATE TABLE IF NOT EXISTS employees (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    name          TEXT    NOT NULL CHECK (length(trim(name)) > 0),
    phone         TEXT    NOT NULL,
    username      TEXT    NOT NULL UNIQUE COLLATE NOCASE,
    password_hash TEXT    NOT NULL,
    role          TEXT    NOT NULL CHECK (role IN ('OWNER','RECEPTIONIST')),
    active        INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0,1))
);

CREATE TABLE IF NOT EXISTS appointments (
    appointment_id INTEGER PRIMARY KEY AUTOINCREMENT,
    patient_id     INTEGER NOT NULL REFERENCES patients(id),
    doctor_id      INTEGER NOT NULL REFERENCES doctors(id),
    date           TEXT    NOT NULL,
    time           TEXT    NOT NULL,                        -- HH:MM
    channel        TEXT    NOT NULL CHECK (channel IN ('PHONE','CLINIC')),
    status         TEXT    NOT NULL CHECK (status IN
        ('BOOKED','CHECKED_IN','IN_CONSULTATION','COMPLETED','CANCELLED','SKIPPED')),
    queue_number   INTEGER CHECK (queue_number > 0),        -- NULL = لسه مفيش (في Java = 0)
    queue_position INTEGER,                                 -- ترتيب الانتظار الحالي (T8)
    check_in_time  TEXT,
    consult_start  TEXT,
    consult_end    TEXT,
    cancelled_at   TEXT                                     -- D12: تاريخ الإلغاء يفضل محفوظ
);
-- R14: حجز فعّال واحد لنفس المريض مع نفس الدكتور في اليوم
CREATE UNIQUE INDEX IF NOT EXISTS ux_appt_active
    ON appointments(patient_id, doctor_id, date) WHERE status <> 'CANCELLED';
-- الدكتور ما يبقاش عنده حجزين فعالين في نفس التاريخ والوقت
CREATE UNIQUE INDEX IF NOT EXISTS ux_appt_doctor_time
    ON appointments(doctor_id, date, time) WHERE status <> 'CANCELLED';
-- رقم الدور ما يتكررش لنفس الدكتور في اليوم
CREATE UNIQUE INDEX IF NOT EXISTS ux_appt_queue_number
    ON appointments(doctor_id, date, queue_number) WHERE queue_number IS NOT NULL;
CREATE INDEX IF NOT EXISTS ix_appt_doctor_date ON appointments(doctor_id, date);
CREATE INDEX IF NOT EXISTS ix_appt_patient ON appointments(patient_id);

CREATE TABLE IF NOT EXISTS payments (
    payment_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    appointment_id  INTEGER NOT NULL REFERENCES appointments(appointment_id),
    amount_piasters INTEGER NOT NULL CHECK (amount_piasters > 0),
    type            TEXT    NOT NULL CHECK (type IN ('PAYMENT','REFUND_DUE','REFUND')),
    at              TEXT    NOT NULL,
    by_employee     INTEGER NOT NULL REFERENCES employees(id),
    note            TEXT
);
CREATE INDEX IF NOT EXISTS ix_payments_appt ON payments(appointment_id);

CREATE TABLE IF NOT EXISTS attendance_records (
    record_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id  INTEGER NOT NULL REFERENCES employees(id),
    login_time   TEXT    NOT NULL,
    logout_time  TEXT,
    shift_hours  INTEGER NOT NULL CHECK (shift_hours > 0),
    late_minutes INTEGER NOT NULL DEFAULT 0 CHECK (late_minutes >= 0),
    status       TEXT    NOT NULL CHECK (status IN ('OPEN','CLOSED'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_attendance_open
    ON attendance_records(employee_id) WHERE status = 'OPEN';

CREATE TABLE IF NOT EXISTS leave_requests (
    leave_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id INTEGER NOT NULL REFERENCES employees(id),
    from_date   TEXT    NOT NULL,
    to_date     TEXT    NOT NULL,
    approved    INTEGER NOT NULL DEFAULT 0 CHECK (approved IN (0,1)),
    approved_by INTEGER REFERENCES employees(id),           -- NULL = لسه (في Java = 0)
    CHECK (from_date <= to_date),
    CHECK ((approved = 0) = (approved_by IS NULL))
);

CREATE TABLE IF NOT EXISTS waiting_list (
    entry_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    patient_id    INTEGER NOT NULL REFERENCES patients(id),
    doctor_id     INTEGER NOT NULL REFERENCES doctors(id),
    date          TEXT    NOT NULL,
    registered_at TEXT    NOT NULL,
    status        TEXT    NOT NULL DEFAULT 'WAITING'
                  CHECK (status IN ('WAITING','CONFIRMED','DECLINED','EXPIRED'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_waiting_active
    ON waiting_list(patient_id, doctor_id, date) WHERE status = 'WAITING';

CREATE TABLE IF NOT EXISTS clinic_settings (
    id            INTEGER PRIMARY KEY CHECK (id = 1),       -- صف واحد بس
    grace_minutes INTEGER NOT NULL CHECK (grace_minutes >= 0),
    shift_hours   INTEGER NOT NULL CHECK (shift_hours > 0),
    shift_start   TEXT    NOT NULL
);
INSERT OR IGNORE INTO clinic_settings VALUES (1, 10, 8, '09:00');

-- الحجوزات والدفعات ما بتتمسحش (D26 / قرارك في الدفع)
CREATE TRIGGER IF NOT EXISTS no_delete_appointments BEFORE DELETE ON appointments
BEGIN SELECT RAISE(ABORT, 'appointments are never deleted'); END;
CREATE TRIGGER IF NOT EXISTS no_delete_payments BEFORE DELETE ON payments
BEGIN SELECT RAISE(ABORT, 'payments are never deleted'); END;
