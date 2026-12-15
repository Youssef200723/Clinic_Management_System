-- Clinic Appointment System - SQLite schema
-- مهم: لازم تتنفذ مع كل اتصال جديد، وإلا الـ FOREIGN KEY مش هتشتغل
PRAGMA foreign_keys = ON;

-- التواريخ: TEXT بصيغة ISO (LocalDate.toString)، التاريخ والوقت: 2026-12-08T09:05
-- الفلوس: INTEGER بالقروش (BigDecimal.movePointRight(2).longValueExact())
-- الـ enums: بتتخزن بـ name() مش بالـ label

-- جدول واحد يولد الـ id لكل الأشخاص (مريض / دكتور / موظف)، فمفيش رقمين متشابهين أبداً.
-- AUTOINCREMENT معناها الرقم ما يتكررش حتى لو اتمسح صف.
CREATE TABLE IF NOT EXISTS persons (
    id    INTEGER PRIMARY KEY AUTOINCREMENT,
    name  TEXT NOT NULL CHECK (length(trim(name)) > 0),
    phone TEXT NOT NULL                                     -- مش فريد (D5)
);

CREATE TABLE IF NOT EXISTS patients (
    id              INTEGER PRIMARY KEY REFERENCES persons(id),
    age             INTEGER NOT NULL CHECK (age BETWEEN 0 AND 150),
    contact_details TEXT,
    active          INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0,1))
);

CREATE TABLE IF NOT EXISTS doctors (
    id             INTEGER PRIMARY KEY REFERENCES persons(id),
    specialty      TEXT    NOT NULL,
    available_from TEXT    NOT NULL,                        -- HH:MM
    available_to   TEXT    NOT NULL,
    daily_capacity INTEGER NOT NULL CHECK (daily_capacity > 0),
    fee_piasters   INTEGER NOT NULL CHECK (fee_piasters >= 0),
    CHECK (available_from < available_to),
    CHECK (available_from GLOB '[0-2][0-9]:[0-5][0-9]' AND available_to GLOB '[0-2][0-9]:[0-5][0-9]')
);

CREATE TABLE IF NOT EXISTS doctor_work_days (
    doctor_id INTEGER NOT NULL REFERENCES doctors(id) ON DELETE CASCADE,
    day       TEXT    NOT NULL CHECK (day IN
        ('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY')),
    PRIMARY KEY (doctor_id, day)
);

CREATE TABLE IF NOT EXISTS employees (
    id            INTEGER PRIMARY KEY REFERENCES persons(id),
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
    cancelled_at   TEXT,                                    -- D12: تاريخ الإلغاء يفضل محفوظ
    CHECK (date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'),
    CHECK (time GLOB '[0-2][0-9]:[0-5][0-9]'),
    CHECK (check_in_time IS NULL OR check_in_time GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),
    CHECK (consult_start IS NULL OR consult_start GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),
    CHECK (consult_end   IS NULL OR consult_end   GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),
    CHECK (cancelled_at  IS NULL OR cancelled_at  GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),
    CHECK ((status = 'CANCELLED') = (cancelled_at IS NOT NULL)),
    CHECK (status <> 'BOOKED' OR queue_number IS NULL),
    CHECK (status NOT IN ('CHECKED_IN','IN_CONSULTATION','COMPLETED','SKIPPED') OR queue_number IS NOT NULL),
    CHECK ((status = 'COMPLETED') = (consult_end IS NOT NULL)),
    CHECK (consult_end IS NULL OR (consult_start IS NOT NULL AND consult_end >= consult_start))
);
-- R14: حجز فعّال واحد لنفس المريض مع نفس الدكتور في اليوم
CREATE UNIQUE INDEX IF NOT EXISTS ux_appt_active
    ON appointments(patient_id, doctor_id, date) WHERE status <> 'CANCELLED';
-- الوقت للتقارير بس: مفيش منع تعارض بالوقت. الترتيب برقم الدور (queue_number) اللي بيتولد بترتيب الحضور.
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
    note            TEXT,
    CHECK (at GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]')
);
CREATE INDEX IF NOT EXISTS ix_payments_appt ON payments(appointment_id);

CREATE TABLE IF NOT EXISTS attendance_records (
    record_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id  INTEGER NOT NULL REFERENCES employees(id),
    login_time   TEXT    NOT NULL,
    logout_time  TEXT,
    shift_hours  INTEGER NOT NULL CHECK (shift_hours > 0),
    late_minutes INTEGER NOT NULL DEFAULT 0 CHECK (late_minutes >= 0),
    status       TEXT    NOT NULL CHECK (status IN ('OPEN','CLOSED')),
    CHECK (login_time GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),
    CHECK (logout_time IS NULL OR logout_time GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]'),
    CHECK ((status = 'OPEN') = (logout_time IS NULL)),
    CHECK (logout_time IS NULL OR logout_time >= login_time)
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
    CHECK ((approved = 0) = (approved_by IS NULL)),
    CHECK (from_date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]' AND to_date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]')
);

CREATE TABLE IF NOT EXISTS waiting_list (
    entry_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    patient_id    INTEGER NOT NULL REFERENCES patients(id),
    doctor_id     INTEGER NOT NULL REFERENCES doctors(id),
    date          TEXT    NOT NULL,
    waiting_number INTEGER NOT NULL CHECK (waiting_number > 0), -- الترتيب (FIFO): من 1 لكل (دكتور، يوم)
    registered_at TEXT    NOT NULL,                     -- للتقارير بس، مش للترتيب
    status        TEXT    NOT NULL DEFAULT 'WAITING'
                  CHECK (status IN ('WAITING','CONFIRMED','DECLINED','EXPIRED')),
    CHECK (date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'),
    CHECK (registered_at GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]T[0-2][0-9]:[0-5][0-9]')
);
-- الرقم ما يتكررش لنفس الدكتور في نفس اليوم (ويبدأ من 1 في اليوم الجديد)
CREATE UNIQUE INDEX IF NOT EXISTS ux_waiting_number
    ON waiting_list(doctor_id, date, waiting_number);
CREATE UNIQUE INDEX IF NOT EXISTS ux_waiting_active
    ON waiting_list(patient_id, doctor_id, date) WHERE status = 'WAITING';

CREATE TABLE IF NOT EXISTS clinic_settings (
    id            INTEGER PRIMARY KEY CHECK (id = 1),       -- صف واحد بس
    grace_minutes INTEGER NOT NULL CHECK (grace_minutes >= 0),
    shift_hours   INTEGER NOT NULL CHECK (shift_hours > 0),
    shift_start   TEXT    NOT NULL CHECK (shift_start GLOB '[0-2][0-9]:[0-5][0-9]')
);
INSERT OR IGNORE INTO clinic_settings VALUES (1, 10, 8, '09:00');

-- الحجوزات والدفعات ما بتتمسحش (D26 / قرارك في الدفع)
CREATE TRIGGER IF NOT EXISTS no_delete_appointments BEFORE DELETE ON appointments
BEGIN SELECT RAISE(ABORT, 'appointments are never deleted'); END;
CREATE TRIGGER IF NOT EXISTS no_delete_payments BEFORE DELETE ON payments
BEGIN SELECT RAISE(ABORT, 'payments are never deleted'); END;

-- مريض أو دكتور أو موظف: الشخص له دور واحد بس
CREATE TRIGGER IF NOT EXISTS one_role_patient BEFORE INSERT ON patients
WHEN EXISTS (SELECT 1 FROM doctors WHERE id = NEW.id) OR EXISTS (SELECT 1 FROM employees WHERE id = NEW.id)
BEGIN SELECT RAISE(ABORT, 'person already has another role'); END;
CREATE TRIGGER IF NOT EXISTS one_role_doctor BEFORE INSERT ON doctors
WHEN EXISTS (SELECT 1 FROM patients WHERE id = NEW.id) OR EXISTS (SELECT 1 FROM employees WHERE id = NEW.id)
BEGIN SELECT RAISE(ABORT, 'person already has another role'); END;
CREATE TRIGGER IF NOT EXISTS one_role_employee BEFORE INSERT ON employees
WHEN EXISTS (SELECT 1 FROM patients WHERE id = NEW.id) OR EXISTS (SELECT 1 FROM doctors WHERE id = NEW.id)
BEGIN SELECT RAISE(ABORT, 'person already has another role'); END;

-- السعة اليومية (R15): شبكة أمان زيادة على فحص BookingService
CREATE TRIGGER IF NOT EXISTS capacity_on_insert BEFORE INSERT ON appointments
WHEN NEW.status <> 'CANCELLED'
BEGIN
    SELECT RAISE(ABORT, 'doctor daily capacity reached')
    WHERE (SELECT COUNT(*) FROM appointments
           WHERE doctor_id = NEW.doctor_id AND date = NEW.date AND status <> 'CANCELLED')
          >= (SELECT daily_capacity FROM doctors WHERE id = NEW.doctor_id);
END;
CREATE TRIGGER IF NOT EXISTS capacity_on_update BEFORE UPDATE OF doctor_id, date, status ON appointments
WHEN NEW.status <> 'CANCELLED'
     AND (OLD.status = 'CANCELLED' OR OLD.doctor_id <> NEW.doctor_id OR OLD.date <> NEW.date)
BEGIN
    SELECT RAISE(ABORT, 'doctor daily capacity reached')
    WHERE (SELECT COUNT(*) FROM appointments
           WHERE doctor_id = NEW.doctor_id AND date = NEW.date AND status <> 'CANCELLED'
             AND appointment_id <> NEW.appointment_id)
          >= (SELECT daily_capacity FROM doctors WHERE id = NEW.doctor_id);
END;

-- الدفع: الرد ما يزيدش عن المدفوع، والحركة ما بتتعدلش (بتتضاف حركة جديدة)
CREATE TRIGGER IF NOT EXISTS refund_limit BEFORE INSERT ON payments
WHEN NEW.type <> 'PAYMENT'
BEGIN
    SELECT RAISE(ABORT, 'refund exceeds the paid amount')
    WHERE NEW.amount_piasters
          + COALESCE((SELECT SUM(amount_piasters) FROM payments
                      WHERE appointment_id = NEW.appointment_id AND type = NEW.type), 0)
          > COALESCE((SELECT SUM(amount_piasters) FROM payments
                      WHERE appointment_id = NEW.appointment_id AND type = 'PAYMENT'), 0);
END;
CREATE TRIGGER IF NOT EXISTS payments_immutable
BEFORE UPDATE OF appointment_id, amount_piasters, type, at, by_employee ON payments
BEGIN SELECT RAISE(ABORT, 'payments cannot be changed, add a new transaction'); END;

CREATE TRIGGER IF NOT EXISTS no_delete_settings BEFORE DELETE ON clinic_settings
BEGIN SELECT RAISE(ABORT, 'settings row cannot be deleted'); END;
