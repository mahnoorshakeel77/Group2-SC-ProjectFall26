package hmteams.business;
import hmteams.business.model.*;
import hmteams.data.StudentFacade;
import java.io.File;
import java.time.LocalDateTime;
import java.util.*;
/** Validates student input and coordinates course viewing and assignment submissions. */
public class StudentController  {
    private final StudentFacade database;
    public StudentController(StudentFacade database) {
        this.database=database;
    }
    public List<Course> coursesForStudent(String id) {
        return database.coursesForStudent(id);
    }
    public List<CourseMaterial> materialsForCourse(String id) {
        return database.materialsForCourse(id);
    }
    public List<Assignment> assignmentsForCourse(String id) {
        return database.assignmentsForCourse(id);
    }
    public List<Submission> submissionsForStudent(String id,int assignmentID) {
        return database.submissionsForStudent(id,assignmentID);
    }
    public Submission submitAssignment(int assignmentID,String studentID,List<File> files,String link) {
        Assignment a=database.findAssignment(assignmentID);
        if(a==null)throw new IllegalArgumentException("Assignment not found.");
        if(!a.getRecipients().contains(studentID))throw new IllegalArgumentException("You are not a recipient of this assignment.");
        if(!LocalDateTime.now().isBefore(a.getDeadline()))throw new IllegalArgumentException("The submission deadline has passed.");
        String l=link(link,"Assignment link");
        checkFiles(files);
        if((files==null||files.isEmpty())&&l.isEmpty())throw new IllegalArgumentException("Attach at least one file or add a link.");
        int version=database.nextSubmissionVersion(studentID,assignmentID);
        List<File> attached=files==null?List.of():files;
        List<String> names=new ArrayList<>();
        for(File f:attached)names.add(f.getName());
        Submission draft=new Submission(0,assignmentID,studentID,version,names,attached,l);
        return database.saveSubmission(draft);
    }
    private static String link(String x,String label) {
        String v=x==null?"":x.trim();
        if(v.length()>255)throw new IllegalArgumentException(label+" must be 255 characters or fewer.");
        if(!v.isEmpty()&&!v.matches("https?://[^\\s]+"))throw new IllegalArgumentException(label+" must be a valid URL beginning with http:// or https://.");
        return v;
    }
    private static void checkFiles(List<File> files) {
        if(files==null)return;
        for(File f:files) {
            if(!f.isFile())throw new IllegalArgumentException("Cannot read attached file: "+f.getName());
            if(f.length()>2L*1024*1024)throw new IllegalArgumentException(f.getName()+" exceeds the 2 MB limit.");
            if(f.getName().length()>255)throw new IllegalArgumentException("File name is too long.");
        }
    }
}
