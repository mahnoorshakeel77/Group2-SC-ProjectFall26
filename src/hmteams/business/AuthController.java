package hmteams.business;
import hmteams.business.model.User;
import hmteams.data.AdministratorFacade;

/** Handles login input and authentication through the administrator's shared user database. */
public class AuthController {
    private final AdministratorFacade database;
    public AuthController(AdministratorFacade database){this.database=database;}
    public User login(String id,String password){
        String userID=id==null?"":id.trim(); String entered=password==null?"":password;
        if(userID.isEmpty()||entered.isEmpty())throw new IllegalArgumentException("Please enter your user ID and password.");
        User user=database.findUserForLogin(userID);
        if(user==null||!user.isActive()||!user.passwordMatches(entered))throw new IllegalArgumentException("Invalid credentials or inactive account.");
        return user;
    }
}
