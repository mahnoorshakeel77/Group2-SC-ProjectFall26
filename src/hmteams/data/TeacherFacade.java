package hmteams.data;
import hmteams.business.model.*;
import java.io.*;
import java.sql.*;
import java.util.*;
/** Database operations owned by teachers: their courses, assignments, materials and grading. */
public class TeacherFacade  {
    public List<Course> coursesForTeacher(String teacherID) {
        List<Course> out=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM course WHERE teacher_id=? AND is_active=1 ORDER BY course_id")) {
            p.setString(1,teacherID);
            try(ResultSet r=p.executeQuery()) {
                while(r.next())out.add(DatabaseSupport.course(c,r));
            }
            return out;
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public Course findCourse(String id) {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM course WHERE course_id=?")) {
            p.setString(1,id);
            try(ResultSet r=p.executeQuery()) {
                return r.next()?DatabaseSupport.course(c,r):null;
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public User getUser(String id) {
        try(Connection c=DatabaseConnection.getConnection()) {
            return DatabaseSupport.userDetails(c,id);
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public Assignment saveAssignment(Assignment a) {
        String sql="INSERT INTO assignment(course_id,title,instructions,deadline,total_marks,reference_link) VALUES(?,?,?,?,?,?)";
        try(Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id;
                try(PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1,a.getCourseID());
                    p.setString(2,a.getTitle());
                    p.setString(3,a.getInstructions());
                    p.setTimestamp(4,Timestamp.valueOf(a.getDeadline()));
                    p.setInt(5,a.getTotalMarks());
                    p.setString(6,a.getReferenceLink());
                    p.executeUpdate();
                    try(ResultSet r=p.getGeneratedKeys()) {
                        r.next();
                        id=r.getInt(1);
                    }
                }
                try(PreparedStatement p=c.prepareStatement("INSERT INTO assignment_recipient(assignment_id,student_id) VALUES(?,?)")) {
                    for(String student:a.getRecipients()) {
                        p.setInt(1,id);
                        p.setString(2,student);
                        p.addBatch();
                    }
                    p.executeBatch();
                }
                DatabaseSupport.insertFiles(c,"assignment_file","assignment_id",id,a.getReferenceAttachments());
                for(String student:a.getRecipients())addNotification(c,student,"New assignment '"+a.getTitle()+"' is due "+hmteams.business.util.Formats.dateTime(a.getDeadline())+".");
                c.commit();
                return new Assignment(id,a.getCourseID(),a.getTitle(),a.getInstructions(),a.getDeadline(),a.getTotalMarks(),a.getRecipients(),DatabaseSupport.names(a.getReferenceAttachments()),a.getReferenceLink());
            }catch(Exception e) {
                c.rollback();
                if(e instanceof SQLException)throw DatabaseSupport.error((SQLException)e);
                throw new IllegalStateException(e);
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public List<Assignment> assignmentsForCourse(String courseID) {
        List<Assignment> out=new ArrayList<>();
        String sql="SELECT * FROM assignment WHERE course_id=? ORDER BY assignment_id";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,courseID);
            try(ResultSet r=p.executeQuery()) {
                while(r.next())out.add(readAssignment(c,r));
            }
            return out;
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public Assignment findAssignment(int id) {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM assignment WHERE assignment_id=?")) {
            p.setInt(1,id);
            try(ResultSet r=p.executeQuery()) {
                return r.next()?readAssignment(c,r):null;
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    private Assignment readAssignment(Connection c,ResultSet r)throws SQLException {
        int id=r.getInt("assignment_id");
        Set<String> recipients=new LinkedHashSet<>();
        try(PreparedStatement p=c.prepareStatement("SELECT student_id FROM assignment_recipient WHERE assignment_id=?")) {
            p.setInt(1,id);
            try(ResultSet x=p.executeQuery()) {
                while(x.next())recipients.add(x.getString(1));
            }
        }
        List<String> names=new ArrayList<>();
        try(PreparedStatement p=c.prepareStatement("SELECT file_name FROM assignment_file WHERE assignment_id=?")) {
            p.setInt(1,id);
            try(ResultSet x=p.executeQuery()) {
                while(x.next())names.add(x.getString(1));
            }
        }
        Assignment a=new Assignment(id,r.getString("course_id"),r.getString("title"),r.getString("instructions"),r.getTimestamp("deadline").toLocalDateTime(),r.getInt("total_marks"),recipients,names,r.getString("reference_link"));
        try {
            a.setReferenceAttachments(DatabaseSupport.files(c,"assignment_file","assignment_id",id));
        }catch(IOException e) {
            throw new SQLException(e);
        }
        return a;
    }
    public CourseMaterial saveMaterial(CourseMaterial m) {
        try(Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id;
                try(PreparedStatement p=c.prepareStatement("INSERT INTO course_material(course_id,title,description,material_link) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1,m.getCourseID());
                    p.setString(2,m.getTitle());
                    p.setString(3,m.getDescription());
                    p.setString(4,m.getLink());
                    p.executeUpdate();
                    try(ResultSet r=p.getGeneratedKeys()) {
                        r.next();
                        id=r.getInt(1);
                    }
                }
                DatabaseSupport.insertFiles(c,"course_material_file","material_id",id,m.getAttachmentFiles());
                try(PreparedStatement p=c.prepareStatement("SELECT student_id FROM enrollment WHERE course_id=?")) {
                    p.setString(1,m.getCourseID());
                    try(ResultSet r=p.executeQuery()) {
                        while(r.next())addNotification(c,r.getString(1),"New course material \""+m.getTitle()+"\" is available in "+m.getCourseID()+".");
                    }
                }
                c.commit();
                return new CourseMaterial(id,m.getCourseID(),m.getTitle(),m.getDescription(),m.getLink(),DatabaseSupport.names(m.getAttachmentFiles()));
            }catch(Exception e) {
                c.rollback();
                if(e instanceof SQLException)throw DatabaseSupport.error((SQLException)e);
                throw new IllegalStateException(e);
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public List<CourseMaterial> materialsForCourse(String id) {
        List<CourseMaterial> out=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM course_material WHERE course_id=? ORDER BY uploaded_at DESC")) {
            p.setString(1,id);
            try(ResultSet r=p.executeQuery()) {
                while(r.next()) {
                    int mid=r.getInt("material_id");
                    List<String> names=new ArrayList<>();
                    try(PreparedStatement q=c.prepareStatement("SELECT file_name FROM course_material_file WHERE material_id=?")) {
                        q.setInt(1,mid);
                        try(ResultSet f=q.executeQuery()) {
                            while(f.next())names.add(f.getString(1));
                        }
                    }
                    CourseMaterial m=new CourseMaterial(mid,id,r.getString("title"),r.getString("description"),r.getString("material_link"),names);
                    m.setUploadedAt(r.getTimestamp("uploaded_at").toLocalDateTime());
                    try {
                        m.setAttachmentFiles(DatabaseSupport.files(c,"course_material_file","material_id",mid));
                    }catch(IOException e) {
                        throw new SQLException(e);
                    }
                    out.add(m);
                }
            }
            return out;
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public Submission findSubmission(int id) {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM submission WHERE submission_id=?")) {
            p.setInt(1,id);
            try(ResultSet r=p.executeQuery()) {
                return r.next()?readSubmission(c,r):null;
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public List<Submission> submissionsForAssignment(int id) {
        List<Submission> out=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM submission WHERE assignment_id=? ORDER BY student_id,submission_version")) {
            p.setInt(1,id);
            try(ResultSet r=p.executeQuery()) {
                while(r.next())out.add(readSubmission(c,r));
            }
            return out;
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public void saveGrade(int submissionID,int marks,String feedback) {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO grade(submission_id,obtained_marks,feedback) VALUES(?,?,?) ON DUPLICATE KEY UPDATE obtained_marks=VALUES(obtained_marks),feedback=VALUES(feedback),graded_at=CURRENT_TIMESTAMP")) {
            p.setInt(1,submissionID);
            p.setInt(2,marks);
            p.setString(3,feedback);
            p.executeUpdate();
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    static void addNotification(Connection c,String userID,String message)throws SQLException {
        try(PreparedStatement p=c.prepareStatement("INSERT INTO notification(user_id,message) VALUES(?,?)")) {
            p.setString(1,userID);
            p.setString(2,message);
            p.executeUpdate();
        }
    }
    static Submission readSubmission(Connection c,ResultSet r)throws SQLException {
        int id=r.getInt("submission_id");
        List<String> names=new ArrayList<>();
        try(PreparedStatement p=c.prepareStatement("SELECT file_name FROM submission_file WHERE submission_id=?")) {
            p.setInt(1,id);
            try(ResultSet f=p.executeQuery()) {
                while(f.next())names.add(f.getString(1));
            }
        }
        Submission s=new Submission(id,r.getInt("assignment_id"),r.getString("student_id"),r.getInt("submission_version"),names,new ArrayList<>(),r.getString("submission_link"));
        try {
            s.setAttachmentFiles(DatabaseSupport.files(c,"submission_file","submission_id",id));
        }catch(IOException e) {
            throw new SQLException(e);
        }
        s.setSubmittedAt(DatabaseSupport.dateTime(r.getTimestamp("submitted_at")));
        try(PreparedStatement p=c.prepareStatement("SELECT obtained_marks,feedback,graded_at FROM grade WHERE submission_id=?")) {
            p.setInt(1,id);
            try(ResultSet g=p.executeQuery()) {
                if(g.next()) {
                    s.setGrade(g.getInt(1),g.getString(2));
                    s.setGradedAt(DatabaseSupport.dateTime(g.getTimestamp(3)));
                }
            }
        }
        return s;
    }
}
