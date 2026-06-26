# 📘 Course Assessment System

This system aims to manage academic assessments by subject in the context of higher education institutions. It organizes classes, allows the creation and application of assessments by teachers, and provides analytical reports on student performance.

> **Note:** I developed this system for my **Databases 1** (Banco de Dados 1) class. Because it was originally a local university project, the source code, database schemas, and system outputs are in Portuguese. This README was translated into English to better showcase the project, but the system logic and SQL queries function perfectly!

---

## 👥 User Profiles

The system is divided into three main profiles:

### 🧑‍💼 Administrator

Responsible for the structural and initial configuration of the system:

- Create classes with identification, semester, and year;
- Register teachers and students and link them to classes;
- Define subjects associated with classes, including the total workload for the semester;
- The system automatically divides each subject into two terms (bimesters).

---

### 👨‍🏫 Teacher

With access only to the classes and subjects under their responsibility, the teacher can:

- Manage a **question bank** per subject:
  - **Objective**: prompt, alternatives, and answer key;
  - **Subjective**: prompt and space for open-ended response;
- Create assessments at any time during the term, defining:
  - Questions selected from their bank;
  - Value assigned to each question;
  - Time available to complete the test;
- Close a term, marking it as completed;
- View reports and charts:
  - Class performance per assessment;
  - Comparisons between assessments;
  - Performance evolution by term.

---

### 👨‍🎓 Student

Students can:

- Take available assessments for their class;
- Consult completed tests, including corrections and grades;
- Track performance charts:
  - By assessment;
  - By term;
  - Evolution throughout the semester.

---

## 🧠 Question Bank

Each teacher maintains their own question bank for each subject:

- **Objective** questions (with alternatives and answer key);
- **Subjective** questions (discursive response).

Questions can be reused in different assessments. The value assigned to each question is defined when assembling the test.

---

## 🎯 System Objectives

- Provide a practical environment for the creation, application, and analysis of academic assessments;
- Promote efficient and structured management of classes and subjects;
- Automate the generation of reports for teachers and students;
- Serve as a practical basis for the study of Databases, focusing on:
  - Conceptual and relational modeling;
  - Normalization;
  - SQL queries with aggregations, joins, and subqueries.

---

## 📊 Planned Reports and Charts

The system will feature a series of reports generated from the completed assessments, aiming to provide relevant information for both teachers and students. The reports will utilize SQL operations such as aggregations, joins, ordering, grouping, and subqueries.

---

### 👨‍🏫 Reports for the Teacher

1. **Class Average per Assessment**
   - Shows the overall class average for each completed assessment.
   - Chart: Bar or line (e.g., Assessment 1, Assessment 2...).

2. **Assessment Comparison**
   - Compares class performance across different assessments within a term.
   - Chart: Grouped bar chart (by assessment and by student).

3. **Average Evolution by Term**
   - Displays the class average in the 1st and 2nd term of the subject.
   - Chart: Line or comparative bar chart per term.

4. **Questions with the Highest Error Rate**
   - Lists the questions students got wrong the most.
   - Chart: Table or horizontal bar chart with the accuracy rate.

---

### 👨‍🎓 Reports for the Student

1. **Performance per Assessment**
   - Shows the grade obtained in each assessment.
   - Chart: Progress line or radar chart.

2. **Comparison with Class Average**
   - Compares the student's grade with the class average in an assessment.
   - Chart: Side-by-side bar chart.

3. **Evolution by Term**
   - Shows the student's average in the 1st and 2nd term.
   - Chart: Line or comparative bar chart.

---

### 🧠 Technical Considerations

- All reports will be implemented based on SQL queries directly in PostgreSQL.
- The queries will make use of:
  - `JOIN` between students, answers, assessments, and questions;
  - `GROUP BY` and functions like `AVG`, `COUNT`, `SUM`;
  - Subqueries to calculate rankings and comparisons;
  - Sorting to present relevant results.