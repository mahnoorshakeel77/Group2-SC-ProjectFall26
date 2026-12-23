package hmteams.data;
import hmteams.business.model.*;
import java.io.*;
import java.sql.*;
import java.time.*;
import java.util.*;
/** Small shared JDBC helpers. SQL operations remain in the three role facades. */
final class DatabaseSupport  {
    private DatabaseSupport()  {
    }
    static RuntimeException error(SQLException e)  {
        return new IllegalStateException("Database operation failed: " + e.getMessage(), e);
    }
    static User user(ResultSet r) throws SQLException  {
        return User.fromDatabase(r.getString("user_id"), r.getString("full_name"), r.getString("email"),
        r.getString("password_salt"), r.getString("password_hash"), Role.valueOf(r.getString("role")), r.getBoolean("is_active"));
    }
    static User userDetails(Connection c, String id) throws SQLException  {
        String sql = "SELECT u.*, s.dob,s.contact AS student_contact,s.semester,p.program_name,d.department_name AS student_department, t.contact AS teacher_contact,t.teacher_rank,d2.department_name AS teacher_department FROM users u LEFT JOIN student s ON s.student_id=u.user_id LEFT JOIN program p ON p.program_id=s.program_id LEFT JOIN department d ON d.department_id=p.department_id LEFT JOIN teacher t ON t.teacher_id=u.user_id LEFT JOIN department d2 ON d2.department_id=t.department_id WHERE u.user_id=?";
        try (PreparedStatement p=c.prepareStatement(sql))  {
            p.setString(1,id);
            try(ResultSet r=p.executeQuery())  {
                if(!r.next()) return null;
                Role role=Role.valueOf(r.getString("role"));
                if(role==Role.STUDENT) return Student.fromDatabase(r.getString("user_id"),r.getString("full_name"),r.getString("email"),r.getString("password_salt"),r.getString("password_hash"),r.getBoolean("is_active"),r.getDate("dob").toLocalDate(),r.getString("student_contact"),r.getInt("semester"),r.getString("program_name"));
                if(role==Role.TEACHER) return Teacher.fromDatabase(r.getString("user_id"),r.getString("full_name"),r.getString("email"),r.getString("password_salt"),r.getString("password_hash"),r.getBoolean("is_active"),r.getString("teacher_contact"),r.getString("teacher_rank"),r.getString("teacher_department"));
                return user(r);
            }
        }
    }
    static Course course(Connection c, ResultSet r) throws SQLException  {
        Course x=new Course(r.getString("course_id"),r.getString("course_name"),r.getString("course_description"));
        x.setTeacherID(r.getString("teacher_id"));
        x.setActive(r.getBoolean("is_active"));
        try(PreparedStatement p=c.prepareStatement("SELECT student_id FROM enrollment WHERE course_id=?")) {
            p.setString(1,x.getCourseID());
            try(ResultSet e=p.executeQuery()) {
                while(e.next())x.addStudent(e.getString(1));
            }
        }
        return x;
    }
    static List<File> files(Connection c,String table,String fk,int id) throws SQLException, IOException  {
        List<File> out=new ArrayList<>();
        String sql="SELECT file_name,file_data FROM "+table+" WHERE "+fk+"=? ORDER BY file_id";
        try(PreparedStatement p=c.prepareStatement(sql)) {
            p.setInt(1,id);
            try(ResultSet r=p.executeQuery()) {
                while(r.next()) {
                    File f=File.createTempFile("hmteams_", "_"+safeName(r.getString(1)));
                    f.deleteOnExit();
                    try(InputStream in=r.getBinaryStream(2);OutputStream os=new FileOutputStream(f)) {
                        byte[] b=new byte[8192];
                        int n;
                        while((n=in.read(b))!=-1)os.write(b,0,n);
                    }
                    out.add(f);
                }
            }
        }
        return out;
    }
    static String safeName(String name) {
        return name==null?"file":name.replaceAll("[^A-Za-z0-9._-]","_");
    }
    static void insertFiles(Connection c,String table,String fk,int id,List<File> files) throws SQLException, IOException  {
        if(files==null)return;
        String sql="INSERT INTO "+table+" ("+fk+",file_name,file_data) VALUES (?,?,?)";
        try(PreparedStatement p=c.prepareStatement(sql)) {
            for(File f:files) {
                if(f==null||!f.isFile())continue;
                p.setInt(1,id);
                p.setString(2,f.getName());
                try(InputStream in=new FileInputStream(f)) {
                    p.setBinaryStream(3,in,(int)f.length());
                    p.executeUpdate();
                }
            }
        }
    }
    static List<String> names(List<File> files) {
        List<String> out=new ArrayList<>();
        if(files!=null)for(File f:files)out.add(f.getName());
        return out;
    }
    static LocalDateTime dateTime(Timestamp t) {
        return t==null?LocalDateTime.now():t.toLocalDateTime();
    }
}
