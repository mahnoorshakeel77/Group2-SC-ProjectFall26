package hmteams.business.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class Course {
    private final String courseID;
    private String courseName, courseDescription, teacherID;
    private boolean active = true;
    private final Set<String> studentIDs = new LinkedHashSet<>();

    public Course(String id, String name, String description) {
        courseID = id; courseName = name; courseDescription = description;
    }
    public String getCourseID() { return courseID; }
    public void setCourseName(String name) { courseName=name; }
    public void setCourseDescription(String description) { courseDescription=description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active=active; }
    public String getCourseName() { return courseName; }
    public String getCourseDescription() { return courseDescription; }
    public String getTeacherID() { return teacherID; }
    public Set<String> getStudentIDs() { return studentIDs; }
    public void setTeacherID(String id) { teacherID = id; }
    public void addStudent(String id) { studentIDs.add(id); }
    @Override public String toString() { return courseID + " - " + courseName; }
}
