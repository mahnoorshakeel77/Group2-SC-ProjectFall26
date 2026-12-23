package hmteams.business.model;

import java.time.LocalDate;

// users row + student row. The department is not stored on the student: it comes from the program.
public class Student extends User {
    private LocalDate dob;   // student.dob
    private String contact;  // student.contact
    private String program;  // student.program_id (shown by name)
    private int semester;    // student.semester

    public Student(String id, String name, String email, String password,
                   LocalDate dob, String contact, int semester, String program) {
        super(id, name, email, password, Role.STUDENT);
        this.dob = dob; this.contact = contact; this.semester = semester; this.program = program;
    }
    public static Student fromDatabase(String id,String name,String email,String salt,String hash,boolean active,LocalDate dob,String contact,int semester,String program) {
        Student s = new Student(id,name,email,"temporary",dob,contact,semester,program);
        s.passwordSalt=salt; s.passwordHash=hash; s.active=active; return s;
    }
    public int getSemester() { return semester; }
    public String getProgram() { return program; }
    public String getDepartment() { return Catalog.departmentOfProgram(program); }
    public LocalDate getDob() { return dob; }
    public String getContact() { return contact; }
    public void updateDetails(LocalDate dob, String contact, int semester, String program) {
        this.dob = dob; this.contact = contact; this.semester = semester; this.program = program;
    }
}
