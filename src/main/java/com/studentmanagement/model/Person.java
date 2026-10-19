package com.studentmanagement.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.studentmanagement.exception.ValidationException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Abstract base class representing an individual within the institution.
 * Demonstrates Abstraction and Encapsulation with protected/private state
 * and declared polymorphic abstract methods.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class Person {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;

    /**
     * Default constructor for JSON deserialization frameworks.
     */
    protected Person() {
    }

    /**
     * Protected constructor for subclasses.
     */
    protected Person(String id, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth) {
        setId(id);
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        this.phoneNumber = phoneNumber != null ? phoneNumber.trim() : "";
        this.dateOfBirth = dateOfBirth;
    }

    protected Person(String id, String firstName, String lastName, String email) {
        this(id, firstName, lastName, email, "", null);
    }

    // ==========================================
    // Abstract Methods (Demonstrating Abstraction)
    // ==========================================

    /**
     * Retrieves the institutional role of the person (e.g., "Student", "Teacher").
     *
     * @return the role descriptor
     */
    @JsonIgnore
    public abstract String getRole();

    /**
     * Formats and returns comprehensive profile details for the person.
     * Subclasses override this method to provide specific polymorphic summaries.
     *
     * @return formatted profile details string
     */
    @JsonIgnore
    public abstract String getDetails();

    // ==========================================
    // Encapsulation: Validated Getters & Setters
    // ==========================================

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("id", "Identifier cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new ValidationException("firstName", "First name cannot be empty.");
        }
        this.firstName = firstName.trim();
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new ValidationException("lastName", "Last name cannot be empty.");
        }
        this.lastName = lastName.trim();
    }

    @JsonIgnore
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("email", "Email address cannot be empty.");
        }
        String trimmed = email.trim();
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("email", "Invalid email address format: '" + trimmed + "'.");
        }
        this.email = trimmed;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber != null ? phoneNumber.trim() : "";
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getRole() + ": " + getFullName() + " [" + id + "]";
    }
}
