package hmteams.business;
import hmteams.data.StudentFacade;
import java.util.List;
/** Reads the current user's persisted notifications. */
public class NotificationController {
    private final StudentFacade database;
    public NotificationController(StudentFacade database){this.database=database;}
    public List<String> forUser(String userID){return database.notificationsFor(userID);}
}
