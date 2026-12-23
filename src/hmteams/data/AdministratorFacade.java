package hmteams.data;
import hmteams.business.model.*;
import java.sql.*;
import java.util.*;
/** Database operations owned by the administrator: accounts, courses, assignments and enrolments. */
public class AdministratorFacade  {
    public User findUserForLogin(String id)  {
        try(Connection c=DatabaseConnection.getConnection()) {
            return DatabaseSupport.userDetails(c,id);
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public User findUser(String id)  {
        return findUserForLogin(id);
    }
    public boolean userExists(String id) {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT 1 FROM users WHERE user_id=?")) {
            p.setString(1,id);
            try(ResultSet r=p.executeQuery()) {
                return r.next();
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public boolean emailInUse(String email,String exceptID) {
        String sql="SELECT 1 FROM users WHERE LOWER(email)=LOWER(?) AND (? IS NULL OR user_id<>?)";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,email);
            p.setString(2,exceptID);
            p.setString(3,exceptID);
            try(ResultSet r=p.executeQuery()) {
                return r.next();
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public List<User> usersByRole(Role role) {
        List<User> out=new ArrayList<>();
        String sql="SELECT user_id FROM users WHERE role=? ORDER BY full_name";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,role.name());
            try(ResultSet r=p.executeQuery()) {
                while(r.next()) {
                    User u=DatabaseSupport.userDetails(c,r.getString(1));
                    if(u!=null)out.add(u);
                }
            }
            return out;
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public void saveUser(User u) {
        try(Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                if(!userExistsOn(c,u.getUserID())) {
                    try(PreparedStatement p=c.prepareStatement("INSERT INTO users(user_id,full_name,email,password_salt,password_hash,role,is_active) VALUES(?,?,?,?,?,?,?)")) {
                        bindUser(p,u);
                        p.executeUpdate();
                    }
                    if(u instanceof Student) {
                        Student s=(Student)u;
                        try(PreparedStatement p=c.prepareStatement("INSERT INTO student(student_id,dob,contact,semester,program_id) VALUES(?,?,?,?,(SELECT program_id FROM program WHERE program_name=?))")) {
                            p.setString(1,s.getUserID());
                            p.setDate(2,java.sql.Date.valueOf(s.getDob()));
                            p.setString(3,s.getContact());
                            p.setInt(4,s.getSemester());
                            p.setString(5,s.getProgram());
                            p.executeUpdate();
                        }
                    }
                    if(u instanceof Teacher) {
                        Teacher t=(Teacher)u;
                        try(PreparedStatement p=c.prepareStatement("INSERT INTO teacher(teacher_id,contact,teacher_rank,department_id) VALUES(?,?,?,(SELECT department_id FROM department WHERE department_name=?))")) {
                            p.setString(1,t.getUserID());
                            p.setString(2,t.getContact());
                            p.setString(3,t.getRank());
                            p.setString(4,t.getDepartment());
                            p.executeUpdate();
                        }
                    }
                }else {
                    try(PreparedStatement p=c.prepareStatement("UPDATE users SET full_name=?,email=?,password_salt=?,password_hash=?,is_active=? WHERE user_id=?")) {
                        p.setString(1,u.getName());
                        p.setString(2,u.getEmail());
                        p.setString(3,u.getPasswordSalt());
                        p.setString(4,u.getPasswordHash());
                        p.setBoolean(5,u.isActive());
                        p.setString(6,u.getUserID());
                        p.executeUpdate();
                    }
                    if(u instanceof Student) {
                        Student s=(Student)u;
                        try(PreparedStatement p=c.prepareStatement("UPDATE student SET dob=?,contact=?,semester=?,program_id=(SELECT program_id FROM program WHERE program_name=?) WHERE student_id=?")) {
                            p.setDate(1,java.sql.Date.valueOf(s.getDob()));
                            p.setString(2,s.getContact());
                            p.setInt(3,s.getSemester());
                            p.setString(4,s.getProgram());
                            p.setString(5,s.getUserID());
                            p.executeUpdate();
                        }
                    }
                    if(u instanceof Teacher) {
                        Teacher t=(Teacher)u;
                        try(PreparedStatement p=c.prepareStatement("UPDATE teacher SET contact=?,teacher_rank=?,department_id=(SELECT department_id FROM department WHERE department_name=?) WHERE teacher_id=?")) {
                            p.setString(1,t.getContact());
                            p.setString(2,t.getRank());
                            p.setString(3,t.getDepartment());
                            p.setString(4,t.getUserID());
                            p.executeUpdate();
                        }
                    }
                }
                c.commit();
            }catch(Exception e) {
                c.rollback();
                if(e instanceof SQLException)throw DatabaseSupport.error((SQLException)e);
                throw new IllegalStateException(e);
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    private static void bindUser(PreparedStatement p,User u)throws SQLException {
        p.setString(1,u.getUserID());
        p.setString(2,u.getName());
        p.setString(3,u.getEmail());
        p.setString(4,u.getPasswordSalt());
        p.setString(5,u.getPasswordHash());
        p.setString(6,u.getRole().name());
        p.setBoolean(7,u.isActive());
    }
    private static boolean userExistsOn(Connection c,String id)throws SQLException {
        try(PreparedStatement p=c.prepareStatement("SELECT 1 FROM users WHERE user_id=?")) {
            p.setString(1,id);
            try(ResultSet r=p.executeQuery()) {
                return r.next();
            }
        }
    }
    public Collection<Course> getCourses() {
        List<Course> out=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM course ORDER BY course_id");ResultSet r=p.executeQuery()) {
            while(r.next())out.add(DatabaseSupport.course(c,r));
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
    public void saveCourse(Course x) {
        try(Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement p=c.prepareStatement("INSERT INTO course(course_id,course_name,course_description,teacher_id,is_active) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE course_name=VALUES(course_name),course_description=VALUES(course_description),teacher_id=VALUES(teacher_id),is_active=VALUES(is_active)")) {
                    p.setString(1,x.getCourseID());
                    p.setString(2,x.getCourseName());
                    p.setString(3,x.getCourseDescription());
                    p.setString(4,x.getTeacherID());
                    p.setBoolean(5,x.isActive());
                    p.executeUpdate();
                }
                try(PreparedStatement p=c.prepareStatement("DELETE FROM enrollment WHERE course_id=?")) {
                    p.setString(1,x.getCourseID());
                    p.executeUpdate();
                }
                try(PreparedStatement p=c.prepareStatement("INSERT INTO enrollment(student_id,course_id) VALUES(?,?)")) {
                    for(String id:x.getStudentIDs()) {
                        p.setString(1,id);
                        p.setString(2,x.getCourseID());
                        p.addBatch();
                    }
                    p.executeBatch();
                }
                c.commit();
            }catch(SQLException e) {
                c.rollback();
                throw e;
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public void removeStudentRegistration(String courseID,String studentID) {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM enrollment WHERE course_id=? AND student_id=?")) {
            p.setString(1,courseID);
            p.setString(2,studentID);
            p.executeUpdate();
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
    public void deactivate(String id) {
        try(Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String role = null;
                try(PreparedStatement p=c.prepareStatement("SELECT role FROM users WHERE user_id=?")) {
                    p.setString(1,id);
                    try(ResultSet r=p.executeQuery()) { if(r.next()) role=r.getString(1); }
                }
                if(role==null) throw new IllegalArgumentException("User not found.");
                try(PreparedStatement p=c.prepareStatement("UPDATE users SET is_active=0 WHERE user_id=?")) {
                    p.setString(1,id); p.executeUpdate();
                }
                if("STUDENT".equals(role)) {
                    try(PreparedStatement p=c.prepareStatement("DELETE FROM enrollment WHERE student_id=?")) {
                        p.setString(1,id); p.executeUpdate();
                    }
                } else if("TEACHER".equals(role)) {
                    try(PreparedStatement p=c.prepareStatement("UPDATE course SET teacher_id=NULL WHERE teacher_id=?")) {
                        p.setString(1,id); p.executeUpdate();
                    }
                }
                c.commit();
            } catch(Exception e) {
                c.rollback();
                if(e instanceof SQLException) throw DatabaseSupport.error((SQLException)e);
                throw new IllegalStateException(e);
            }
        }catch(SQLException e) {
            throw DatabaseSupport.error(e);
        }
    }
}
