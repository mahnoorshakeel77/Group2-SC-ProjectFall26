package hmteams.data;
import hmteams.business.model.*;
import java.io.*;
import java.sql.*;
import java.util.*;
/** Database operations owned by students: registered courses, materials, assignments and submissions. */
public class StudentFacade  {
    public List<Course> coursesForStudent(String id) {
        List<Course> out=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT c.* FROM course c JOIN enrollment e ON e.course_id=c.course_id WHERE e.student_id=? AND c.is_active=1 ORDER BY c.course_id")) {
            p.setString(1,id);
            try(ResultSet r=p.executeQuery()) {
                while(r.next())out.add(DatabaseSupport.course(c,r));
            }
            return out;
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
    public List<Assignment> assignmentsForCourse(String id) {
        List<Assignment> out=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM assignment WHERE course_id=? ORDER BY assignment_id")) {
            p.setString(1,id);
            try(ResultSet r=p.executeQuery()) {
                while(r.next()) {
                    int aid=r.getInt("assignment_id");
                    Set<String> recipients=new LinkedHashSet<>();
                    try(PreparedStatement q=c.prepareStatement("SELECT student_id FROM assignment_recipient WHERE assignment_id=?")) {
                        q.setInt(1,aid);
                        try(ResultSet x=q.executeQuery()) {
                            while(x.next())recipients.add(x.getString(1));
                        }
                    }
                    List<String> files=new ArrayList<>();
                    try(PreparedStatement q=c.prepareStatement("SELECT file_name FROM assignment_file WHERE assignment_id=?")) {
                        q.setInt(1,aid);
                        try(ResultSet x=q.executeQuery()) {
                            while(x.next())files.add(x.getString(1));
                        }
                    }
                    Assignment a=new Assignment(aid,id,r.getString("title"),r.getString("instructions"),r.getTimestamp("deadline").toLocalDateTime(),r.getInt("total_marks"),recipients,files,r.getString("reference_link"));
                    try {
                        a.setReferenceAttachments(DatabaseSupport.files(c,"assignment_file","assignment_id",aid));
                    }catch(IOException e) {
                        throw new SQLException(e);
                    }
                    out.add(a);
                }
            }
            return out;
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public Submission saveSubmission(Submission s) {
        try(Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id;
                try(PreparedStatement p=c.prepareStatement("INSERT INTO submission(assignment_id,student_id,submission_version,submission_link) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
                    p.setInt(1,s.getAssignmentID());
                    p.setString(2,s.getStudentID());
                    p.setInt(3,s.getVersion());
                    p.setString(4,s.getLink());
                    p.executeUpdate();
                    try(ResultSet r=p.getGeneratedKeys()) {
                        r.next();
                        id=r.getInt(1);
                    }
                }
                DatabaseSupport.insertFiles(c,"submission_file","submission_id",id,s.getAttachmentFiles());
                c.commit();
                return new Submission(id,s.getAssignmentID(),s.getStudentID(),s.getVersion(),DatabaseSupport.names(s.getAttachmentFiles()),s.getAttachmentFiles(),s.getLink());
            }catch(Exception e) {
                c.rollback();
                if(e instanceof SQLException)throw DatabaseSupport.error((SQLException)e);
                throw new IllegalStateException(e);
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public List<Submission> submissionsForStudent(String studentID,int assignmentID) {
        List<Submission> out=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM submission WHERE student_id=? AND assignment_id=? ORDER BY submission_version")) {
            p.setString(1,studentID);
            p.setInt(2,assignmentID);
            try(ResultSet r=p.executeQuery()) {
                while(r.next())out.add(TeacherFacade.readSubmission(c,r));
            }
            return out;
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public List<String> notificationsFor(String userID) {
        List<String> out=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT message,created_at FROM notification WHERE user_id=? ORDER BY created_at DESC")) {
            p.setString(1,userID);
            try(ResultSet r=p.executeQuery()) {
                while(r.next())out.add(hmteams.business.util.Formats.dateTime(r.getTimestamp("created_at").toLocalDateTime())+" - "+r.getString("message"));
            }
            return out;
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public Assignment findAssignment(int id) {
        return new TeacherFacade().findAssignment(id);
    }
    public int nextSubmissionVersion(String studentID,int assignmentID) {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT COALESCE(MAX(submission_version),0)+1 FROM submission WHERE student_id=? AND assignment_id=?")) {
            p.setString(1,studentID);
            p.setInt(2,assignmentID);
            try(ResultSet r=p.executeQuery()) {
                r.next();
                return r.getInt(1);
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
}
