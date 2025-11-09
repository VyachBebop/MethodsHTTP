package com.example.methodshttp;

import model.Teacher;
import model.TeacherDTO;
import org.springframework.web.bind.annotation.*;

import java.util.*;


@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private List<Teacher> teachers = new ArrayList<>();

    ///Получить всех учителей
    @GetMapping("/all")
    public List<Teacher> getAllTeachers() {
         return teachers;
    }
    ///Получить учителя по ID
    @GetMapping("/{id}")
    public Teacher getTeacherById(@PathVariable int id) {
        for (Teacher t : teachers) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }
    ///Поиск по имени/фамилии
    @GetMapping("/search")
    public List<Teacher> searchTeachers(@RequestParam(required = false) String firstName,
                                        @RequestParam(required = false) String lastName) {

        List<Teacher> result = new ArrayList<>();

        for (Teacher t : teachers) {
            boolean matches = true;

            if (firstName != null && !firstName.isEmpty()) {
                matches = matches && t.getFirstName().equalsIgnoreCase(firstName);
            }
            if (lastName != null && !lastName.isEmpty()) {
                matches = matches && t.getLastName().equalsIgnoreCase(lastName);
            }

            if (matches) {
                result.add(t);
            }
        }

        return result;
    }
    ///Получить учителей по предмету
    @GetMapping("/subject/{subject}")
    public List<Teacher> getTeacherBySubject(@PathVariable String subject) {

        List<Teacher> result = new ArrayList<>();
        for (Teacher t : teachers) {
            if (t.getSubject().equalsIgnoreCase(subject)) {
                result.add(t);
            }
        }
        return result;
    }
    /// Фильтр по стажу и зарплате
    @GetMapping("/filter")
    public List<Teacher> filterTeachers(
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) Integer maxExperience,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary) {

        List<Teacher> result = new ArrayList<>();

        for (Teacher t : teachers) {
            boolean matches = true;


            if (minExperience != null && t.getExperience() < minExperience) {
                matches = false;
            }
            if (maxExperience != null && t.getExperience() > maxExperience) {
                matches = false;
            }


            if (minSalary != null && t.getSalary() < minSalary) {
                matches = false;
            }
            if (maxSalary != null && t.getSalary() > maxSalary) {
                matches = false;
            }

            if (matches) {
                result.add(t);
            }
        }

        return result;
    }

    /// Получить только активных учителей
    @GetMapping("/active")
    public List<Teacher> getActiveTeachers() {
        List<Teacher> result = new ArrayList<>();

        for (Teacher t : teachers) {
            if (t.getActive() != null && t.getActive()) {
                result.add(t);
            }
        }

        return result;
    }

    /// Получить количество учителей
    @GetMapping("/count")
    public int getTeacherCount() {
        return teachers.size();
    }




    /// Количество учителей по предметам
    @GetMapping("/count-by-subject")
    public Map<String, Integer> getCountBySubject() {
        Map<String, Integer> subjectCount = new HashMap<>();

        for (Teacher t : teachers) {
            String subject = t.getSubject();

            if (subject != null && !subject.isEmpty()) {
                if (subjectCount.containsKey(subject)) {
                    subjectCount.put(subject, subjectCount.get(subject) + 1);
                } else {
                    subjectCount.put(subject, 1);
                }
            }
        }
        return subjectCount;
    }



    ///Добавить нового учителя
    @PostMapping("/add")
    public String addTeacher(@RequestBody TeacherDTO teacher) {
        if (teacher.getFirstName() == null
                || teacher.getFirstName().length() < 2
                || teacher.getFirstName().length() > 50) {
            return "First Name must be between 2 and 50 characters";
        }
        if (teacher.getLastName() == null
                || teacher.getLastName().length() < 2
                || teacher.getLastName().length() > 50) {
            return "Last Name must be between 2 and 50 characters";
        }
        if (teacher.getSubject() == null) {
            return "Subject must not be null";
        }
        if (teacher.getExperience() < 0 || teacher.getExperience() > 50) {
            return "Experience must be between 0 and 50";
        }
        if (teacher.getSalary() <= 0 || teacher.getSalary() > 100000) {
            return "Salary must be between 0 and 100000";
        }
        boolean duplicate = teachers.stream()
                .anyMatch(t -> t.getFirstName().equalsIgnoreCase(teacher.getFirstName())
                        && t.getLastName().equalsIgnoreCase(teacher.getLastName()));
        if (duplicate) {
            return "Teacher with the same first and last name already exists!";
        }

        teachers.add(new Teacher(
                teachers.size() + 1,
                teacher.getFirstName(),
                teacher.getLastName(),
                teacher.getSubject(),
                teacher.getExperience(),
                teacher.getSalary(),
                null,
                true
        ));

        return "success";
    }


    /// Добавить несколько учителей

    @PostMapping("/add-bulk")
    public String addTeachersBulk(@RequestBody List<TeacherDTO> newTeachers) {

        for (TeacherDTO dto : newTeachers) {

            if (dto.getFirstName() == null || dto.getFirstName().length() < 2 || dto.getFirstName().length() > 50) {
                return "Invalid first name for one of the teachers";
            }
            if (dto.getLastName() == null || dto.getLastName().length() < 2 || dto.getLastName().length() > 50) {
                return "Invalid last name for one of the teachers";
            }
            if (dto.getSubject() == null) {
                return "Subject must not be null";
            }
            if (dto.getExperience() < 0 || dto.getExperience() > 50) {
                return "Experience must be between 0 and 50";
            }
            if (dto.getSalary() <= 0 || dto.getSalary() > 100000) {
                return "Salary must be between 0 and 100000";
            }

            boolean duplicate = false;
            for (Teacher existing : teachers) {
                if (existing.getFirstName().equalsIgnoreCase(dto.getFirstName())
                        && existing.getLastName().equalsIgnoreCase(dto.getLastName())) {
                    duplicate = true;
                    break;
                }
            }

            if (duplicate) {
                return "Duplicate teacher found: " + dto.getFirstName() + " " + dto.getLastName();
            }


            Teacher newTeacher = new Teacher(
                    teachers.size() + 1,
                    dto.getFirstName(),
                    dto.getLastName(),
                    dto.getSubject(),
                    dto.getExperience(),
                    dto.getSalary(),
                    dto.getEmail(),
                    dto.getActive()
            );

            teachers.add(newTeacher);
        }

        return "All teachers added successfully";
    }


    /// Полное обновление учителя
    @PutMapping("/update/{id}")
    public String updateTeacher(@PathVariable int id, @RequestBody TeacherDTO updatedTeacher) {


        Teacher existingTeacher = null;
        for (Teacher t : teachers) {
            if (t.getId() == id) {
                existingTeacher = t;
                break;
            }
        }

        if (existingTeacher == null) {
            return "Teacher with ID " + id + " not found";
        }

        // Проверки на корректность
        if (updatedTeacher.getFirstName() == null || updatedTeacher.getFirstName().length() < 2 || updatedTeacher.getFirstName().length() > 50) {
            return "First Name must be between 2 and 50 characters";
        }
        if (updatedTeacher.getLastName() == null || updatedTeacher.getLastName().length() < 2 || updatedTeacher.getLastName().length() > 50) {
            return "Last Name must be between 2 and 50 characters";
        }
        if (updatedTeacher.getSubject() == null) {
            return "Subject must not be null";
        }
        if (updatedTeacher.getExperience() < 0 || updatedTeacher.getExperience() > 50) {
            return "Experience must be between 0 and 50";
        }
        if (updatedTeacher.getSalary() <= 0 || updatedTeacher.getSalary() > 100000) {
            return "Salary must be between 0 and 100000";
        }

        for (Teacher t : teachers) {
            if (t.getId() != id &&
                    t.getFirstName().equalsIgnoreCase(updatedTeacher.getFirstName()) &&
                    t.getLastName().equalsIgnoreCase(updatedTeacher.getLastName())) {
                return "Duplicate teacher: " + updatedTeacher.getFirstName() + " " + updatedTeacher.getLastName();
            }
        }

        existingTeacher.setFirstName(updatedTeacher.getFirstName());
        existingTeacher.setLastName(updatedTeacher.getLastName());
        existingTeacher.setSubject(updatedTeacher.getSubject());
        existingTeacher.setExperience(updatedTeacher.getExperience());
        existingTeacher.setSalary(updatedTeacher.getSalary());
        existingTeacher.setEmail(updatedTeacher.getEmail());
        existingTeacher.setActive(updatedTeacher.getActive());

        return "Teacher with ID " + id + " updated successfully";
    }


    /// Частичное обновление
    @PatchMapping("/update-partial/{id}")
    public String updateTeacherPartial(@PathVariable int id, @RequestBody TeacherDTO partialUpdate) {

        Teacher existingTeacher = null;
        for (Teacher t : teachers) {
            if (t.getId() == id) {
                existingTeacher = t;
                break;
            }
        }

        if (existingTeacher == null) {
            return "Teacher with ID " + id + " not found";
        }

        if (partialUpdate.getFirstName() != null) {
            if (partialUpdate.getFirstName().length() < 2 || partialUpdate.getFirstName().length() > 50) {
                return "First Name must be between 2 and 50 characters";
            }
            existingTeacher.setFirstName(partialUpdate.getFirstName());
        }

        if (partialUpdate.getLastName() != null) {
            if (partialUpdate.getLastName().length() < 2 || partialUpdate.getLastName().length() > 50) {
                return "Last Name must be between 2 and 50 characters";
            }
            existingTeacher.setLastName(partialUpdate.getLastName());
        }

        if (partialUpdate.getSubject() != null) {
            existingTeacher.setSubject(partialUpdate.getSubject());
        }

        if (partialUpdate.getExperience() != null) {
            if (partialUpdate.getExperience() < 0 || partialUpdate.getExperience() > 50) {
                return "Experience must be between 0 and 50";
            }
            existingTeacher.setExperience(partialUpdate.getExperience());
        }

        if (partialUpdate.getSalary() != null) {
            if (partialUpdate.getSalary() <= 0 || partialUpdate.getSalary() > 100000) {
                return "Salary must be between 0 and 100000";
            }
            existingTeacher.setSalary(partialUpdate.getSalary());
        }

        if (partialUpdate.getEmail() != null) {
            existingTeacher.setEmail(partialUpdate.getEmail());
        }

        if (partialUpdate.getActive() != null) {
            existingTeacher.setActive(partialUpdate.getActive());
        }

        return "Teacher with ID " + id + " partially updated successfully";
    }


    ///Деактивировать учителя
    @PutMapping("/deactivate/{id}")
    public String deactivateTeacher(@PathVariable int id) {


        Teacher existingTeacher = null;
        for (Teacher t : teachers) {
            if (t.getId() == id) {
                existingTeacher = t;
                break;
            }
        }


        if (existingTeacher == null) {
            return "Teacher with ID " + id + " not found";
        }

        if (!existingTeacher.getActive()) {
            return "Teacher with ID " + id + " is already deactivated";
        }

        existingTeacher.setActive(false);

        return "Teacher with ID " + id + " has been deactivated successfully";
    }

    /// Активировать учителя
    @PutMapping("/activate/{id}")
    public String activateTeacher(@PathVariable int id) {
        Teacher existingTeacher = null;

        for (Teacher t : teachers) {
            if (t.getId() == id) {
                existingTeacher = t;
                break;
            }
        }

        if (existingTeacher == null) {
            return "Teacher with ID " + id + " not found";
        }

        if (existingTeacher.getActive()) {
            return "Teacher with ID " + id + " is already active";
        }

        existingTeacher.setActive(true);
        return "Teacher with ID " + id + " has been activated successfully";
    }

    /// Повысить зарплату
    @PutMapping("/increase-salary/{id}")
    public String increaseSalary(@PathVariable int id, @RequestParam double percent) {
        Teacher existingTeacher = null;

        for (Teacher t : teachers) {
            if (t.getId() == id) {
                existingTeacher = t;
                break;
            }
        }

        if (existingTeacher == null) {
            return "Teacher with ID " + id + " not found";
        }

        if (percent <= 0) {
            return "Percent must be positive";
        }

        double newSalary = existingTeacher.getSalary() + (existingTeacher.getSalary() * percent / 100);
        if (newSalary > 100000) {
            return "Salary cannot exceed 100000";
        }

        existingTeacher.setSalary(newSalary);
        return "Salary increased by " + percent + "% for teacher with ID " + id;
    }

    /// Удалить учителя по ID
    @DeleteMapping("/delete/{id}")
    public String deleteTeacher(@PathVariable int id) {
        Teacher teacherToRemove = null;

        for (Teacher t : teachers) {
            if (t.getId() == id) {
                teacherToRemove = t;
                break;
            }
        }

        if (teacherToRemove == null) {
            return "Teacher with ID " + id + " not found";
        }

        teachers.remove(teacherToRemove);
        return "Teacher with ID " + id + " has been deleted";
    }
    /// Удалить всех учителей предмета

    @DeleteMapping("/delete-by-subject/{subject}")
    public String deleteBySubject(@PathVariable String subject) {
        int count = 0;
        List<Teacher> toRemove = new ArrayList<>();

        for (Teacher t : teachers) {
            if (t.getSubject().equalsIgnoreCase(subject)) {
                toRemove.add(t);
                count++;
            }
        }

        teachers.removeAll(toRemove);

        if (count == 0) {
            return "No teachers found for subject: " + subject;
        }

        return "Deleted " + count + " teachers for subject: " + subject;
    }

    /// Удалить всех неактивных учителей
    @DeleteMapping("/delete-inactive")
    public String deleteInactiveTeachers() {
        int count = 0;
        List<Teacher> toRemove = new ArrayList<>();

        for (Teacher t : teachers) {
            if (!t.getActive()) {
                toRemove.add(t);
                count++;
            }
        }

        teachers.removeAll(toRemove);

        if (count == 0) {
            return "No inactive teachers found";
        }

        return "Deleted " + count + " inactive teachers";
    }

}
