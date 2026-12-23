package hmteams.business;
import hmteams.business.model.*;
import hmteams.data.AdministratorFacade;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.regex.Pattern;
/** Validates administrator input and applies account, course, teacher-assignment and enrolment rules. */
public class AdminController  {
    private final AdministratorFacade database;
    public AdminController(AdministratorFacade database) {
        this.database=database;
    }
    public List<User> usersByRole(Role role) {
        return database.usersByRole(role);
    }
    public Collection<Course> getCourses() {
        return database.getCourses();
    }
    public void addStudent(String id,String name,String email,String password,String dob,String contact,String semester,String program) {
        id=studentID(id);
        if(database.userExists(id))throw new IllegalArgumentException("That user ID already exists.");
        String n=required(name,"Student name",50),e=email(email,"Student email"),pw=password(password);
        LocalDate d=pastDate(dob,"Date of birth");
        String ct=contact(contact);
        int sem=semester(semester);
        String prog=requireProgram(program);
        if(database.emailInUse(e,null))throw new IllegalArgumentException("That email is already used by another user.");
        database.saveUser(new Student(id,n,e,pw,d,ct,sem,prog));
    }
    public void addTeacher(String id,String name,String email,String password,String contact,String rank,String department) {
        id=teacherID(id);
        if(database.userExists(id))throw new IllegalArgumentException("That user ID already exists.");
        String n=required(name,"Teacher name",50),e=email(email,"Teacher email"),pw=password(password),ct=contact(contact),rk=requireRank(rank),dep=requireDepartment(department);
        if(database.emailInUse(e,null))throw new IllegalArgumentException("That email is already used by another user.");
        database.saveUser(new Teacher(id,n,e,pw,ct,rk,dep));
    }
    public void updateStudent(String id,String name,String email,String newPassword,String dob,String contact,String semester,String program) {
        User u=database.findUser(id);
        if(!(u instanceof Student))throw new IllegalArgumentException("Student record not found.");
        String n=required(name,"Student name",50),e=email(email,"Student email");
        LocalDate d=pastDate(dob,"Date of birth");
        String ct=contact(contact);
        int sem=semester(semester);
        String prog=requireProgram(program);
        if(database.emailInUse(e,id))throw new IllegalArgumentException("That email is already used by another user.");
        changePassword(u,newPassword);
        u.setName(n);
        u.setEmail(e);
        ((Student)u).updateDetails(d,ct,sem,prog);
        database.saveUser(u);
    }
    public void updateTeacher(String id,String name,String email,String newPassword,String contact,String rank,String department) {
        User u=database.findUser(id);
        if(!(u instanceof Teacher))throw new IllegalArgumentException("Teacher record not found.");
        String n=required(name,"Teacher name",50),e=email(email,"Teacher email"),ct=contact(contact),rk=requireRank(rank),dep=requireDepartment(department);
        if(database.emailInUse(e,id))throw new IllegalArgumentException("That email is already used by another user.");
        changePassword(u,newPassword);
        u.setName(n);
        u.setEmail(e);
        ((Teacher)u).updateDetails(ct,rk,dep);
        database.saveUser(u);
    }
    public void deactivate(String id) {
        database.deactivate(id);
    }
    public void activate(String id) {
    User u=database.findUser(id);
    if(u==null)throw new IllegalArgumentException("User not found.");
    if(u.isActive())throw new IllegalArgumentException("This user is already active.");
    u.setActive(true);
    database.saveUser(u);
    }
    public void addCourse(String id,String name,String description) {
        id=required(id,"Course ID",10);
        if(database.findCourse(id)!=null)throw new IllegalArgumentException("Course ID must be unique.");
        database.saveCourse(new Course(id,required(name,"Course name",50),optional(description,"Course description",300)));
    }
    public void updateCourse(String id,String name,String description) {
        Course c=requireCourse(id);
        c.setCourseName(required(name,"Course name",50));
        c.setCourseDescription(optional(description,"Course description",300));
        database.saveCourse(c);
    }
    public void deactivateCourse(String id) {
        Course c=requireCourse(id);
        c.setActive(false);
        database.saveCourse(c);
    }
    public void assignTeacher(String courseID,String teacherID) {
        Course c=requireCourse(courseID);
        User t=database.findUser(teacherID);
        if(!(t instanceof Teacher)||!t.isActive())throw new IllegalArgumentException("Select an active teacher.");
        c.setTeacherID(teacherID);
        database.saveCourse(c);
    }
    public void registerStudent(String courseID,String studentID) {
        Course c=requireCourse(courseID);
        User s=database.findUser(studentID);
        if(!(s instanceof Student)||!s.isActive())throw new IllegalArgumentException("Select an active student.");
        if(c.getStudentIDs().contains(studentID))throw new IllegalArgumentException("Student is already registered for this course.");
        c.addStudent(studentID);
        database.saveCourse(c);
    }
    public void removeStudentRegistration(String courseID,String studentID) {
        Course c=requireCourse(courseID);
        if(!c.getStudentIDs().contains(studentID))return;
        database.removeStudentRegistration(courseID,studentID);
    }
    private Course requireCourse(String id) {
        Course c=database.findCourse(id);
        if(c==null)throw new IllegalArgumentException("Select a valid course.");
        return c;
    }
    private static void changePassword(User u,String x) {
        if(x!=null&&!x.isEmpty())u.setPassword(password(x));
    }
    private static String requireProgram(String v) {
        if(!Catalog.isProgram(v))throw new IllegalArgumentException("Select a program from the list.");
        return v;
    }
    private static String requireDepartment(String v) {
        if(!Catalog.isDepartment(v))throw new IllegalArgumentException("Select a department from the list.");
        return v;
    }
    private static String requireRank(String v) {
        if(!Catalog.isRank(v))throw new IllegalArgumentException("Select a rank from the list.");
        return v;
    }
    private static String required(String x,String label,int max) {
        String v=x==null?"":x.trim();
        if(v.isEmpty())throw new IllegalArgumentException(label+" is required.");
        if(v.length()>max)throw new IllegalArgumentException(label+" must be "+max+" characters or fewer.");
        return v;
    }
    private static String optional(String x,String label,int max) {
        String v=x==null?"":x.trim();
        if(v.length()>max)throw new IllegalArgumentException(label+" must be "+max+" characters or fewer.");
        return v;
    }
    private static String studentID(String x) {
        String v=required(x,"Student ID",20);
        if(!v.matches("\\d{11}"))throw new IllegalArgumentException("Student ID must be exactly 11 digits (registration number).");
        return v;
    }
    private static String teacherID(String x) {
        String v=required(x,"Teacher ID",20);
        if(!v.matches("\\d{1,6}"))throw new IllegalArgumentException("Teacher ID must be 1 to 6 digits.");
        return v;
    }
    private static String password(String x) {
        if(x==null||!x.matches("[A-Za-z0-9]{6,20}"))throw new IllegalArgumentException("Password must be 6 to 20 letters and digits only.");
        return x;
    }
    private static String email(String x,String label) {
        String v=required(x,label,50);
        if(!Pattern.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$",v))throw new IllegalArgumentException("Enter a valid "+label+".");
        return v;
    }
    private static String contact(String x) {
        String v=required(x,"Contact number",15);
        if(!v.matches("\\d+"))throw new IllegalArgumentException("Contact number must contain digits only (maximum 15).");
        return v;
    }
    private static int semester(String x) {
        try {
            int n=Integer.parseInt(required(x,"Semester",2));
            if(n>=1&&n<=8)return n;
        }catch(Exception ignored) {
        }
        throw new IllegalArgumentException("Semester must be a whole number from 1 to 8.");
    }
    private static LocalDate pastDate(String x,String label) {
        try {
            LocalDate d=LocalDate.parse(required(x,label,10),DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT));
            if(d.isBefore(LocalDate.now()))return d;
        }catch(Exception ignored) {
        }
        throw new IllegalArgumentException(label+" must be a valid date earlier than today in DD/MM/YYYY format.");
    }
}
