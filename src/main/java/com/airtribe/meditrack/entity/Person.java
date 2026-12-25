package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

/**
 * Base class representing a person in the clinic (Doctor or Patient).
 */
public abstract class Person extends MedicalEntity {

    private String name;
    private int age;
    private String phone;
    private String email;

    protected Person(String id, String name, int age, String phone) throws InvalidDataException {
        this(id, name, age, phone, "na@meditrack.local");
    }

    protected Person(String id, String name, int age, String phone, String email) throws InvalidDataException {
        super(id);
        setName(name);
        setAge(age);
        setPhone(phone);
        setEmail(email);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidDataException {
        Validator.validateNonEmpty(name, "Name");
        this.name = name.trim();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) throws InvalidDataException {
        Validator.validateAge(age);
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) throws InvalidDataException {
        Validator.validatePhone(phone);
        this.phone = phone.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws InvalidDataException {
        Validator.validateEmail(email);
        this.email = email.trim();
    }

    @Override
    public String toString() {
        return String.format("%s[id=%s, name=%s, age=%d, phone=%s, email=%s]",
                getEntityType(), getId(), name, age, phone, email);
    }
}
