package hmteams.business.model;

public class Teacher extends User {
    private String contact, rank, department;
    public Teacher(String id, String name, String email, String password,
                   String contact, String rank, String department) {
        super(id, name, email, password, Role.TEACHER);
        this.contact = contact; this.rank = rank; this.department = department;
    }
    public static Teacher fromDatabase(String id,String name,String email,String salt,String hash,boolean active,String contact,String rank,String department) {
        Teacher t = new Teacher(id,name,email,"temporary",contact,rank,department);
        t.passwordSalt=salt; t.passwordHash=hash; t.active=active; return t;
    }
    public String getContact() { return contact; }
    public String getRank() { return rank; }
    public String getDepartment() { return department; }
    public void updateDetails(String contact,String rank,String department) { this.contact=contact;this.rank=rank;this.department=department; }
}
