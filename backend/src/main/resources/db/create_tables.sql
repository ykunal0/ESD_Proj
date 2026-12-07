-- =====================================================================
-- Use case 8.7 Placement History : create_tables.sql
-- Only the tables of the Academic-ERP UML needed by 8.7.
-- Tables + columns only; keys, checks and indexes are in alter_tables.sql.
-- students.specialisation (FK to a table 8.7 does not use) is left out.
-- =====================================================================

CREATE TABLE departments (
  department_id INT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(50) NOT NULL,
  capacity      INT         NOT NULL
);

CREATE TABLE employees (
  employee_id     INT AUTO_INCREMENT PRIMARY KEY,
  first_name      VARCHAR(50)  NOT NULL,
  last_name       VARCHAR(50),
  email           VARCHAR(100) NOT NULL,
  title           VARCHAR(50),
  photograph_path VARCHAR(255),
  department      INT
);

CREATE TABLE domains (
  domain_id     INT AUTO_INCREMENT PRIMARY KEY,
  program       VARCHAR(50) NOT NULL,
  batch         VARCHAR(10) NOT NULL,
  capacity      INT         NOT NULL,
  qualification VARCHAR(100)
);

CREATE TABLE organisations (
  id      INT AUTO_INCREMENT PRIMARY KEY,
  name    VARCHAR(100) NOT NULL,
  address VARCHAR(255)
);

CREATE TABLE placement (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  organisation  INT          NOT NULL,
  profile       VARCHAR(100) NOT NULL,
  description   VARCHAR(500),
  intake        INT,
  minimum_grade DECIMAL(4,2)
);

CREATE TABLE students (
  student_id      INT AUTO_INCREMENT PRIMARY KEY,
  roll_number     VARCHAR(20)  NOT NULL,
  first_name      VARCHAR(50)  NOT NULL,
  last_name       VARCHAR(50),
  email           VARCHAR(100) NOT NULL,
  photograph_path VARCHAR(255),
  cgpa            DECIMAL(4,2),
  total_credits   INT,
  graduation_year INT          NOT NULL,
  domain          INT,
  placement_id    INT
);

CREATE TABLE placement_student (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  placement_id   INT          NOT NULL,
  student_id     INT          NOT NULL,
  cv_application VARCHAR(255),
  about          VARCHAR(500),
  acceptance     VARCHAR(20)  NOT NULL DEFAULT 'APPLIED',
  comments       VARCHAR(500),
  date           DATE         NOT NULL
);

CREATE TABLE alumni (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  student_id     INT          NOT NULL,
  email          VARCHAR(100) NOT NULL,
  contact_number VARCHAR(15)
);

CREATE TABLE alumni_organisation (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  organisation INT          NOT NULL,
  alumni_id    INT          NOT NULL,
  position     VARCHAR(100) NOT NULL,
  joining_date DATE         NOT NULL,
  leaving_date DATE
);
