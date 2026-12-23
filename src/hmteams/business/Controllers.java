package hmteams.business;

import hmteams.data.*;

/** Creates the three role facades and gives each controller only the access it needs. */
public class Controllers {
    public final AuthController auth;
    public final AdminController admin;
    public final TeacherController teacher;
    public final StudentController student;
    public final NotificationController notifications;
    public Controllers() {
        AdministratorFacade administrator = new AdministratorFacade();
        TeacherFacade teacherData = new TeacherFacade();
        StudentFacade studentData = new StudentFacade();
        auth = new AuthController(administrator);
        admin = new AdminController(administrator);
        teacher = new TeacherController(teacherData);
        student = new StudentController(studentData);
        notifications = new NotificationController(studentData);
    }
}
