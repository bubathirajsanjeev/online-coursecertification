package com.example.occ;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
class DataInitializer {
    @Bean
    CommandLineRunner seed(CourseRepository courses, ModuleRepository modules, LessonRepository lessons, StudentRepository students) {
        return args -> {
            if(courses.count()==0) {
                Course c=courses.save(new Course("Java Full Stack Development",
                    "Complete Java Full Stack Course from Core Java to Spring Boot and REST API"));
                String[][] names={{"Core Java","Java syntax, OOP, inheritance, polymorphism and exception handling"},
                    {"Advanced Java","Collections, multithreading and file handling"},{"JDBC","Database connectivity and CRUD"},
                    {"Hibernate and JPA","ORM, entities and relationships"},{"Spring Framework","IoC, DI and beans"},
                    {"Spring MVC","Controllers, request mapping and views"},{"Spring Boot","Auto configuration and starters"},
                    {"REST API","HTTP methods, JSON and API design"},{"MySQL Integration","Database design and queries"},
                    {"Full Stack Project","Build and test an integrated application"}};
                for(int i=0;i<names.length;i++) {
                    CourseModule m=new CourseModule(); m.course=c; m.title=names[i][0]; m.description=names[i][1]; m.moduleOrder=i+1;
                    modules.save(m);
                    Lesson l=new Lesson(); l.module=m; l.title="Introduction to "+m.title;
                    l.content="Welcome to "+m.title+". This lesson introduces the key concepts and practical skills in this module.";
                    l.lessonOrder=1; lessons.save(l);
                }
            }
            if(students.findByEmail("admin@example.com").isEmpty()) {
                Student admin=new Student("Administrator","admin@example.com",new BCryptPasswordEncoder().encode("Admin@123"));
                admin.role="ADMIN"; students.save(admin);
            }
        };
    }
}
