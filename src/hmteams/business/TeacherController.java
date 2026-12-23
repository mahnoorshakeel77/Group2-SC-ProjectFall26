package hmteams.business;
import hmteams.business.model.*;
import hmteams.data.TeacherFacade;
import java.io.File;
import java.time.*;
import java.time.format.*;
import java.util.*;
/** Validates teacher input and coordinates assignment, material and grading actions. */
public class TeacherController  {
    private final TeacherFacade database;
    public TeacherController(TeacherFacade database) {
        this.database=database;
    }
    public List<Course> coursesForTeacher(String id) {
        return database.coursesForTeacher(id);
    }
    public List<Assignment> assignmentsForCourse(String id) {
        return database.assignmentsForCourse(id);
    }
    public List<CourseMaterial> materialsForCourse(String id) {
        return database.materialsForCourse(id);
    }
    public List<Submission> submissionsForAssignment(int id) {
        return database.submissionsForAssignment(id);
    }
    public User getUser(String id) {
        return database.getUser(id);
    }
    public Assignment createAssignment(String courseID,String title,String instructions,String deadline,String marks,boolean allStudents,Set<String> selected,List<File> referenceFiles,String referenceLink) {
        Course c=requireCourse(courseID);
        if(c.getTeacherID()==null)throw new IllegalArgumentException("Assign a teacher to this course first.");
        Set<String> recipients=new LinkedHashSet<>();
        if(allStudents)recipients.addAll(c.getStudentIDs());
        else if(selected!=null)recipients.addAll(selected);
        if(recipients.isEmpty())throw new IllegalArgumentException("Select at least one registered student.");
        if(!c.getStudentIDs().containsAll(recipients))throw new IllegalArgumentException("Recipients must be registered in this course.");
        String t=required(title,"Assignment title",50),instr=required(instructions,"Instructions",500);
        LocalDateTime due=futureDateTime(deadline);
        int total=totalMarks(marks);
        String link=link(referenceLink,"Reference link");
        checkFiles(referenceFiles);
        Assignment draft=new Assignment(0,courseID,t,instr,due,total,recipients,fileNames(referenceFiles),link);
        draft.setReferenceAttachments(referenceFiles);
        return database.saveAssignment(draft);
    }
    public CourseMaterial uploadMaterial(String courseID,String title,String description,String link,List<File> files) {
        requireCourse(courseID);
        String t=required(title,"Material title",50),d=optional(description,"Description",300),l=link(link,"Link");
        checkFiles(files);
        if((files==null||files.isEmpty())&&l.isEmpty())throw new IllegalArgumentException("Attach at least one file or add a link.");
        CourseMaterial draft=new CourseMaterial(0,courseID,t,d,l,fileNames(files));
        draft.setAttachmentFiles(files);
        return database.saveMaterial(draft);
    }
    public void grade(int submissionID,String marks,String feedback) {
        Submission s=database.findSubmission(submissionID);
        if(s==null)throw new IllegalArgumentException("Submission not found.");
        Assignment a=database.findAssignment(s.getAssignmentID());
        if(a==null)throw new IllegalArgumentException("Assignment not found.");
        int m;
        try {
            m=Integer.parseInt(required(marks,"Obtained marks",3));
        }catch(Exception e) {
            throw new IllegalArgumentException("Obtained marks must be a whole number.");
        }
        if(m<0||m>a.getTotalMarks())throw new IllegalArgumentException("Marks must be between 0 and "+a.getTotalMarks()+".");
        database.saveGrade(submissionID,m,optional(feedback,"Feedback",200));
    }
    private Course requireCourse(String id) {
        Course c=database.findCourse(id);
        if(c==null)throw new IllegalArgumentException("Select a valid course.");
        return c;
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
    private static LocalDateTime futureDateTime(String x) {
        try {
            LocalDateTime d=LocalDateTime.parse(required(x,"Deadline",16),DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT));
            if(d.isAfter(LocalDateTime.now()))return d;
        }catch(Exception ignored) {
        }
        throw new IllegalArgumentException("Deadline must be a future date in DD/MM/YYYY HH:MM format.");
    }
    private static int totalMarks(String x) {
        try {
            int n=Integer.parseInt(required(x,"Total marks",3));
            if(n>=1&&n<=999)return n;
        }catch(Exception ignored) {
        }
        throw new IllegalArgumentException("Total marks must be a whole number from 1 to 999.");
    }
    private static String link(String x,String label) {
        String v=optional(x,label,255);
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
    private static List<String> fileNames(List<File> files) {
        List<String> n=new ArrayList<>();
        if(files!=null)for(File f:files)n.add(f.getName());
        return n;
    }
}
