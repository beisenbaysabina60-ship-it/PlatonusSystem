# SQLite дерекқор схемасы

Бұл құжат `src/main/java/kz/platonus/database/DatabaseInitializer.java` ішіндегі DDL-мен сәйкестендірілген. Толық ER суреті: `images/database.png`; PlantUML көзі: `source/database.puml`.

| Кесте | Негізгі бағандар | Байланыстар / шектеулер |
|---|---|---|
| `users` | `id`, `full_name`, `email`, `role` | `email` UNIQUE |
| `students` | `id`, `user_id`, `student_number`, `group_name` | `user_id` → users.id UNIQUE; `student_number` UNIQUE |
| `teachers` | `id`, `user_id`, `department`, `academic_degree` | `user_id` → users.id UNIQUE |
| `admins` | `id`, `user_id`, `admin_level` | `user_id` → users.id UNIQUE |
| `courses` | `id`, `course_name`, `course_code`, `credits` | `course_code` UNIQUE; credits > 0 |
| `student_groups` | `id`, `group_name`, `specialty` | `group_name` UNIQUE |
| `lessons` | `id`, `course_id`, `teacher_id`, `group_id`, `lesson_date`, `start_time`, `end_time`, `room` | courses.id, teachers.id, student_groups.id FK |
| `attendance` | `id`, `student_id`, `lesson_id`, `status`, `recorded_at`, `comment` | students.id, lessons.id FK; `(student_id, lesson_id)` UNIQUE |
| `grades` | `id`, `student_id`, `course_id`, `score`, `letter_grade` | students.id, courses.id FK; score 0–100; `(student_id, course_id)` UNIQUE |

**Рөлдер туралы:** алты рөлдің барлығы `users.role` TEXT өрісінде сақтала алады. Қазіргі схема тек Student, Teacher және Admin үшін жеке профиль кестелерін жасайды; DeanOfficeStaff, DepartmentHead және ITAdministrator рөлдеріне жеке профиль кестесі жоқ.
