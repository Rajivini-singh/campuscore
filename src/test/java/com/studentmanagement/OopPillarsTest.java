package com.studentmanagement;

import com.studentmanagement.exception.ValidationException;
import com.studentmanagement.model.Person;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.Teacher;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.service.StudentServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Verification of the Four Pillars of Object-Oriented Programming")
class OopPillarsTest {

    @Test
    @DisplayName("Pillar 1: Encapsulation - Private fields and validated state mutation")
    void testEncapsulation() {
        Student student = new Student("STU-100", "John", "Doe", "john.doe@campus.edu", "Computer Science", "Semester 1");

        // Verify state is accessible only via getters
        assertEquals("John Doe", student.getFullName());
        assertEquals("john.doe@campus.edu", student.getEmail());

        // Verify mutator validation protects internal state from corruption
        assertThrows(ValidationException.class, () -> student.setEmail("not-an-email"));
        assertThrows(ValidationException.class, () -> student.setSemester("Semester 99"));
        assertThrows(ValidationException.class, () -> student.setFirstName(""));

        // Verify valid update works as expected
        student.setEmail("john.updated@campus.edu");
        assertEquals("john.updated@campus.edu", student.getEmail());
    }

    @Test
    @DisplayName("Pillar 2: Inheritance - Student and Teacher extend Person")
    void testInheritance() {
        Student student = new Student("STU-100", "Alice", "Smith", "alice@campus.edu", "Computer Science", "Semester 2");
        Teacher teacher = new Teacher("TCH-200", "Dr. Robert", "Brown", "robert.b@campus.edu", "Computer Science", "Algorithms");

        // Verify both are subclasses of Person
        assertTrue(student instanceof Person, "Student must be an instance of Person");
        assertTrue(teacher instanceof Person, "Teacher must be an instance of Person");

        // Verify inherited common behaviors from Person
        assertEquals("Alice Smith", student.getFullName());
        assertEquals("Dr. Robert Brown", teacher.getFullName());
        assertEquals("alice@campus.edu", student.getEmail());
        assertEquals("robert.b@campus.edu", teacher.getEmail());
    }

    @Test
    @DisplayName("Pillar 3: Polymorphism - Dynamic method dispatch across Person hierarchy")
    void testPolymorphism() {
        List<Person> people = new ArrayList<>();
        people.add(new Student("STU-101", "Alice", "Smith", "alice@campus.edu", "Computer Science", "Semester 4"));
        people.add(new Teacher("TCH-201", "Dr. Alan", "Turing", "turing@campus.edu", "Computer Science", "Theory of Computation"));

        // Polymorphic dynamic method dispatch: same method invocation executes distinct subclass logic
        List<String> roles = people.stream().map(Person::getRole).toList();
        assertEquals("Student", roles.get(0));
        assertEquals("Teacher", roles.get(1));

        List<String> details = people.stream().map(Person::getDetails).toList();
        assertTrue(details.get(0).contains("Student [ID: STU-101"));
        assertTrue(details.get(1).contains("Teacher [ID: TCH-201"));
    }

    @Test
    @DisplayName("Pillar 4: Abstraction - Abstract Person class and Service Interface contracts")
    void testAbstraction() {
        // 1. Verify Person is defined as an abstract class
        assertTrue(Modifier.isAbstract(Person.class.getModifiers()), "Person class must be declared abstract");

        // 2. Verify Service abstraction: interface decouples consumer from implementation
        StudentService service = new StudentServiceImpl();
        service.clear();
        service.addStudent(new Student("STU-OOP-100", "Grace", "Hopper", "grace@campus.edu", "Computer Science", "Semester 1"));

        assertEquals(1, service.getTotalStudentCount());
        assertTrue(service.findById("STU-OOP-100").isPresent());
    }
}
