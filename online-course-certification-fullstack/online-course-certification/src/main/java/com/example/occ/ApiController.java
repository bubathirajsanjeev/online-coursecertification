package com.example.occ;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ApiController {
    private final StudentRepository students;
    private final CourseRepository courses;
    private final ModuleRepository modules;
    private final LessonRepository lessons;
    private final EnrollmentRepository enrollments;
    private final AssessmentRepository assessments;
    private final QuestionRepository questions;
    private final ModuleResultRepository results;
    private final CertificateRepository certificates;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public ApiController(StudentRepository students, CourseRepository courses, ModuleRepository modules,
        LessonRepository lessons, EnrollmentRepository enrollments, AssessmentRepository assessments,
        QuestionRepository questions, ModuleResultRepository results, CertificateRepository certificates) {
        this.students=students; this.courses=courses; this.modules=modules; this.lessons=lessons;
        this.enrollments=enrollments; this.assessments=assessments; this.questions=questions;
        this.results=results; this.certificates=certificates;
    }

    @PostMapping("/auth/register")
    public Map<String,Object> register(@RequestBody Map<String,String> body) {
        String name=required(body,"name"), email=required(body,"email").toLowerCase(), password=required(body,"password");
        if(password.length()<6) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password must contain at least 6 characters");
        if(students.findByEmail(email).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
        Student s=students.save(new Student(name,email,encoder.encode(password)));
        return Map.of("id",s.id,"name",s.name,"email",s.email,"role",s.role);
    }

    @PostMapping("/auth/login")
    public Map<String,Object> login(@RequestBody Map<String,String> body) {
        String email=required(body,"email").toLowerCase(), password=required(body,"password");
        Student s=students.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
        if(!encoder.matches(password,s.passwordHash)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
        return Map.of("id",s.id,"name",s.name,"email",s.email,"role",s.role);
    }

    @GetMapping("/courses")
    public List<Map<String,Object>> getCourses() {
        return courses.findByActiveTrue().stream().map(this::courseDto).toList();
    }

    @PostMapping("/admin/courses")
    public Map<String,Object> createCourse(@RequestBody Map<String,String> body) {
        Course c=courses.save(new Course(required(body,"title"),body.getOrDefault("description","")));
        return courseDto(c);
    }

    @PostMapping("/admin/courses/{courseId}/modules")
    public Map<String,Object> createModule(@PathVariable Long courseId,@RequestBody Map<String,Object> body) {
        Course c=courses.findById(courseId).orElseThrow(()->notFound("Course"));
        CourseModule m=new CourseModule(); m.course=c; m.title=required(body,"title");
        m.description=String.valueOf(body.getOrDefault("description",""));
        m.moduleOrder=Integer.parseInt(String.valueOf(body.getOrDefault("moduleOrder",1)));
        m=modules.save(m); return moduleDto(m);
    }

    @GetMapping("/courses/{courseId}/modules")
    public List<Map<String,Object>> getModules(@PathVariable Long courseId) {
        return modules.findByCourseIdOrderByModuleOrder(courseId).stream().map(this::moduleDto).toList();
    }

    @PostMapping("/admin/modules/{moduleId}/lessons")
    public Map<String,Object> createLesson(@PathVariable Long moduleId,@RequestBody Map<String,Object> body) {
        CourseModule m=modules.findById(moduleId).orElseThrow(()->notFound("Module"));
        Lesson l=new Lesson(); l.module=m; l.title=required(body,"title");
        l.content=String.valueOf(body.getOrDefault("content",""));
        l.lessonOrder=Integer.parseInt(String.valueOf(body.getOrDefault("lessonOrder",1)));
        l=lessons.save(l); return lessonDto(l);
    }

    @GetMapping("/modules/{moduleId}/lessons")
    public List<Map<String,Object>> getLessons(@PathVariable Long moduleId) {
        return lessons.findByModuleIdOrderByLessonOrder(moduleId).stream().map(this::lessonDto).toList();
    }

    @PostMapping("/students/{studentId}/courses/{courseId}/enroll")
    public Map<String,Object> enroll(@PathVariable Long studentId,@PathVariable Long courseId) {
        Student s=students.findById(studentId).orElseThrow(()->notFound("Student"));
        Course c=courses.findById(courseId).orElseThrow(()->notFound("Course"));
        if(!enrollments.existsByStudentIdAndCourseId(studentId,courseId)) {
            Enrollment e=new Enrollment(); e.student=s; e.course=c; enrollments.save(e);
        }
        return Map.of("message","Enrollment successful","studentId",studentId,"courseId",courseId);
    }

    @PostMapping("/admin/modules/{moduleId}/assessment")
    public Map<String,Object> createAssessment(@PathVariable Long moduleId,@RequestBody(required=false) Map<String,Object> body) {
        CourseModule m=modules.findById(moduleId).orElseThrow(()->notFound("Module"));
        Assessment a=assessments.findByModuleId(moduleId).orElseGet(Assessment::new);
        a.module=m; if(body!=null && body.get("passMark")!=null) a.passMark=Integer.parseInt(body.get("passMark").toString());
        a=assessments.save(a); return Map.of("id",a.id,"moduleId",moduleId,"passMark",a.passMark);
    }

    @PostMapping("/admin/assessments/{assessmentId}/questions")
    public Map<String,Object> addQuestion(@PathVariable Long assessmentId,@RequestBody Map<String,String> body) {
        Assessment a=assessments.findById(assessmentId).orElseThrow(()->notFound("Assessment"));
        Question q=new Question(); q.assessment=a; q.questionText=required(body,"questionText");
        q.optionA=required(body,"optionA"); q.optionB=required(body,"optionB");
        q.optionC=required(body,"optionC"); q.optionD=required(body,"optionD");
        q.correctOption=required(body,"correctOption").toUpperCase();
        if(!List.of("A","B","C","D").contains(q.correctOption)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"correctOption must be A, B, C or D");
        q=questions.save(q); return Map.of("id",q.id,"questionText",q.questionText);
    }

    @GetMapping("/students/{studentId}/modules/{moduleId}/questions")
    public List<Map<String,Object>> getQuestions(@PathVariable Long studentId,@PathVariable Long moduleId) {
        requireEnrollment(studentId,moduleId);
        Assessment a=assessments.findByModuleId(moduleId).orElseThrow(()->notFound("Assessment"));
        return questions.findByAssessmentId(a.id).stream().map(q->Map.<String,Object>of(
            "id",q.id,"questionText",q.questionText,"optionA",q.optionA,"optionB",q.optionB,"optionC",q.optionC,"optionD",q.optionD)).toList();
    }

    @PostMapping("/students/{studentId}/modules/{moduleId}/submit")
    @Transactional
    public Map<String,Object> submit(@PathVariable Long studentId,@PathVariable Long moduleId,@RequestBody Map<String,String> answers) {
        requireEnrollment(studentId,moduleId);
        Assessment a=assessments.findByModuleId(moduleId).orElseThrow(()->notFound("Assessment"));
        List<Question> qs=questions.findByAssessmentId(a.id);
        if(qs.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Assessment has no questions");
        int correct=0;
        for(Question q:qs) if(q.correctOption.equalsIgnoreCase(answers.getOrDefault(String.valueOf(q.id),""))) correct++;
        int score=(int)Math.round(correct*100.0/qs.size()); boolean passed=score>=a.passMark;
        Student s=students.findById(studentId).orElseThrow(()->notFound("Student"));
        CourseModule m=modules.findById(moduleId).orElseThrow(()->notFound("Module"));
        ModuleResult r=results.findByStudentIdAndModuleId(studentId,moduleId).orElseGet(ModuleResult::new);
        r.student=s; r.module=m; r.score=score; r.passed=passed; results.save(r);
        return Map.of("score",score,"passed",passed,"passMark",a.passMark,"correctAnswers",correct,"totalQuestions",qs.size());
    }

    @GetMapping("/students/{studentId}/progress")
    public Map<String,Object> progress(@PathVariable Long studentId) {
        List<ModuleResult> rs=results.findByStudentId(studentId);
        return Map.of("studentId",studentId,"completedModules",rs.stream().filter(r->r.passed).count(),
            "results",rs.stream().map(r->Map.of("moduleId",r.module.id,"moduleTitle",r.module.title,"score",r.score,"passed",r.passed)).toList());
    }

    @PostMapping("/students/{studentId}/courses/{courseId}/certificate")
    public Map<String,Object> issueCertificate(@PathVariable Long studentId,@PathVariable Long courseId) {
        Student s=students.findById(studentId).orElseThrow(()->notFound("Student"));
        Course c=courses.findById(courseId).orElseThrow(()->notFound("Course"));
        List<CourseModule> ms=modules.findByCourseIdOrderByModuleOrder(courseId);
        if(ms.isEmpty() || ms.stream().anyMatch(m->results.findByStudentIdAndModuleId(studentId,m.id).filter(r->r.passed).isEmpty()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Complete and pass every module assessment first");
        Certificate cert=certificates.findByStudentIdAndCourseId(studentId,courseId).orElseGet(Certificate::new);
        cert.student=s; cert.course=c;
        if(cert.verificationCode==null) cert.verificationCode=UUID.randomUUID().toString();
        cert=certificates.save(cert);
        return Map.of("certificateId",cert.id,"studentName",s.name,"courseTitle",c.title,"verificationCode",cert.verificationCode,"issuedAt",cert.issuedAt.toString());
    }

    @GetMapping("/certificates/verify/{code}")
    public Map<String,Object> verify(@PathVariable String code) {
        Certificate c=certificates.findByVerificationCode(code).orElseThrow(()->notFound("Certificate"));
        return Map.of("valid",true,"studentName",c.student.name,"courseTitle",c.course.title,"issuedAt",c.issuedAt.toString());
    }

    private void requireEnrollment(Long studentId,Long moduleId) {
        CourseModule m=modules.findById(moduleId).orElseThrow(()->notFound("Module"));
        if(!enrollments.existsByStudentIdAndCourseId(studentId,m.course.id)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Enroll in this course first");
    }
    private Map<String,Object> courseDto(Course c) { return Map.of("id",c.id,"title",c.title,"description",c.description==null?"":c.description,"active",c.active); }
    private Map<String,Object> moduleDto(CourseModule m) { return Map.of("id",m.id,"courseId",m.course.id,"courseTitle",m.course.title,"title",m.title,"description",m.description==null?"":m.description,"moduleOrder",m.moduleOrder); }
    private Map<String,Object> lessonDto(Lesson l) { return Map.of("id",l.id,"moduleId",l.module.id,"title",l.title,"content",l.content==null?"":l.content,"lessonOrder",l.lessonOrder); }
    private String required(Map<String,?> b,String key) {
        Object v=b.get(key); if(v==null || v.toString().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,key+" is required");
        return v.toString().trim();
    }
    private ResponseStatusException notFound(String what) { return new ResponseStatusException(HttpStatus.NOT_FOUND,what+" not found"); }
}
