-- =====================================================================
-- Use case 8.7 Placement History : alter_tables.sql
-- Unique keys, CHECK constraints (MySQL 8.0.16+), foreign keys, indexes.
-- =====================================================================

-- ---------- Unique keys ----------
ALTER TABLE departments   ADD CONSTRAINT uq_dept_name   UNIQUE (name);
ALTER TABLE employees     ADD CONSTRAINT uq_emp_email   UNIQUE (email);
ALTER TABLE domains       ADD CONSTRAINT uq_domain      UNIQUE (program, batch);
ALTER TABLE students      ADD CONSTRAINT uq_stu_email   UNIQUE (email);
ALTER TABLE students      ADD CONSTRAINT uq_stu_roll    UNIQUE (roll_number);
ALTER TABLE organisations ADD CONSTRAINT uq_org_name    UNIQUE (name);
ALTER TABLE alumni        ADD CONSTRAINT uq_alumni_stu  UNIQUE (student_id);   -- Student 1 : 0..1 Alumni
ALTER TABLE alumni        ADD CONSTRAINT uq_alumni_mail UNIQUE (email);
ALTER TABLE placement_student ADD CONSTRAINT uq_ps UNIQUE (placement_id, student_id); -- one application per offer

-- ---------- CHECK constraints ----------
ALTER TABLE departments ADD CONSTRAINT chk_dept_capacity  CHECK (capacity > 0);
ALTER TABLE domains     ADD CONSTRAINT chk_domain_capacity CHECK (capacity > 0);
ALTER TABLE placement   ADD CONSTRAINT chk_intake    CHECK (intake IS NULL OR intake > 0);
ALTER TABLE placement   ADD CONSTRAINT chk_min_grade CHECK (minimum_grade IS NULL OR minimum_grade BETWEEN 0 AND 10);
ALTER TABLE students    ADD CONSTRAINT chk_cgpa      CHECK (cgpa IS NULL OR cgpa BETWEEN 0 AND 10);
ALTER TABLE students    ADD CONSTRAINT chk_grad_year CHECK (graduation_year BETWEEN 2000 AND 2100);
ALTER TABLE placement_student ADD CONSTRAINT chk_acceptance
  CHECK (acceptance IN ('APPLIED', 'SELECTED', 'REJECTED'));
-- "Presently working" (leaving_date in the future) cannot be a CHECK: CURRENT_DATE is non-deterministic.
ALTER TABLE alumni_organisation ADD CONSTRAINT chk_ao_dates
  CHECK (leaving_date IS NULL OR leaving_date >= joining_date);

-- ---------- Foreign keys ----------
ALTER TABLE employees ADD CONSTRAINT fk_emp_dept
  FOREIGN KEY (department) REFERENCES departments(department_id) ON DELETE SET NULL;

ALTER TABLE students ADD CONSTRAINT fk_stu_domain
  FOREIGN KEY (domain) REFERENCES domains(domain_id) ON DELETE SET NULL;

-- Final offer the student accepted; NULL = unplaced
ALTER TABLE students ADD CONSTRAINT fk_stu_placement
  FOREIGN KEY (placement_id) REFERENCES placement(id) ON DELETE SET NULL;

-- RESTRICT: placement history must survive; an organisation cannot be deleted while it has offers/alumni
ALTER TABLE placement ADD CONSTRAINT fk_pl_org
  FOREIGN KEY (organisation) REFERENCES organisations(id) ON DELETE RESTRICT;

ALTER TABLE placement_student ADD CONSTRAINT fk_ps_placement
  FOREIGN KEY (placement_id) REFERENCES placement(id) ON DELETE CASCADE;
ALTER TABLE placement_student ADD CONSTRAINT fk_ps_student
  FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE;

ALTER TABLE alumni ADD CONSTRAINT fk_alumni_student
  FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE;

ALTER TABLE alumni_organisation ADD CONSTRAINT fk_ao_org
  FOREIGN KEY (organisation) REFERENCES organisations(id) ON DELETE RESTRICT;
ALTER TABLE alumni_organisation ADD CONSTRAINT fk_ao_alumni
  FOREIGN KEY (alumni_id) REFERENCES alumni(id) ON DELETE CASCADE;

-- ---------- Indexes ----------
-- InnoDB already indexes every FK column; only the filter / lookup columns need their own.
CREATE INDEX idx_stu_grad_year ON students(graduation_year);
CREATE INDEX idx_ao_org_leave  ON alumni_organisation(organisation, leaving_date);
