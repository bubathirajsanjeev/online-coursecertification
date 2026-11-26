package com.example.occ;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

interface StudentRepository extends JpaRepository<Student,Long> {
    Optional<Student> findByEmail(String email);
}
interface CourseRepository extends JpaRepository<Course,Long> {
    List<Course> findByActiveTrue();
}
interface ModuleRepository extends JpaRepository<CourseModule,Long> {
    List<CourseModule> findByCourseIdOrderByModuleOrder(Long courseId);
}
interface LessonRepository extends JpaRepository<Lesson,Long> {
    List<Lesson> findByModuleIdOrderByLessonOrder(Long moduleId);
}
interface EnrollmentRepository extends JpaRepository<Enrollment,Long> {
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
    List<Enrollment> findByStudentId(Long studentId);
}
interface AssessmentRepository extends JpaRepository<Assessment,Long> {
    Optional<Assessment> findByModuleId(Long moduleId);
}
interface QuestionRepository extends JpaRepository<Question,Long> {
    List<Question> findByAssessmentId(Long assessmentId);
}
interface ModuleResultRepository extends JpaRepository<ModuleResult,Long> {
    Optional<ModuleResult> findByStudentIdAndModuleId(Long studentId, Long moduleId);
    List<ModuleResult> findByStudentId(Long studentId);
}
interface CertificateRepository extends JpaRepository<Certificate,Long> {
    Optional<Certificate> findByVerificationCode(String code);
    Optional<Certificate> findByStudentIdAndCourseId(Long studentId, Long courseId);
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
}
