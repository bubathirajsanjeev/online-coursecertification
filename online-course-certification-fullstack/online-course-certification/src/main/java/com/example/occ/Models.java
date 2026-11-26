package com.example.occ;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false) String name;
    @Column(nullable=false, unique=true) String email;
    @Column(nullable=false) String passwordHash;
    String role = "STUDENT";
    LocalDateTime createdAt = LocalDateTime.now();
    protected Student() {}
    Student(String name, String email, String passwordHash) { this.name=name; this.email=email; this.passwordHash=passwordHash; }
}

@Entity
class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false) String title;
    @Column(length=2000) String description;
    boolean active = true;
    protected Course() {}
    Course(String title, String description) { this.title=title; this.description=description; }
}

@Entity
@Table(name="course_modules")
class CourseModule {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) Course course;
    @Column(nullable=false) String title;
    @Column(length=2000) String description;
    int moduleOrder;
    protected CourseModule() {}
}

@Entity
class Lesson {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) CourseModule module;
    String title;
    @Column(length=10000) String content;
    int lessonOrder;
    protected Lesson() {}
}

@Entity
class Enrollment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) Student student;
    @ManyToOne(optional=false) Course course;
    LocalDateTime enrolledAt=LocalDateTime.now();
    protected Enrollment() {}
}

@Entity
class Assessment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @OneToOne(optional=false) CourseModule module;
    int passMark=70;
    protected Assessment() {}
}

@Entity
class Question {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) Assessment assessment;
    @Column(length=2000) String questionText;
    String optionA, optionB, optionC, optionD, correctOption;
    protected Question() {}
}

@Entity
class ModuleResult {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) Student student;
    @ManyToOne(optional=false) CourseModule module;
    int score;
    boolean passed;
    LocalDateTime completedAt=LocalDateTime.now();
    protected ModuleResult() {}
}

@Entity
class Certificate {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) Student student;
    @ManyToOne(optional=false) Course course;
    @Column(unique=true) String verificationCode;
    LocalDateTime issuedAt=LocalDateTime.now();
    protected Certificate() {}
}
