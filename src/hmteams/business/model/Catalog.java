package hmteams.business.model;

import java.util.LinkedHashMap;
import java.util.Map;

// Fixed lists used by the dropdowns. They match the starting rows of the department and program tables.
public final class Catalog {
    private Catalog() {}

    // program name -> department name (every program belongs to exactly one department)
    public static final Map<String, String> PROGRAM_DEPARTMENT = new LinkedHashMap<>();
    static {
        PROGRAM_DEPARTMENT.put("BS Computer Science", "Computer Science");
        PROGRAM_DEPARTMENT.put("BS Software Engineering", "Software Engineering");
        PROGRAM_DEPARTMENT.put("BBA", "Business Administration");
        PROGRAM_DEPARTMENT.put("BS Information Technology", "Information Technology");
    }
    public static final String[] PROGRAMS = PROGRAM_DEPARTMENT.keySet().toArray(new String[0]);
    public static final String[] DEPARTMENTS = {"Computer Science", "Software Engineering", "Business Administration", "Information Technology"};
    public static final String[] RANKS = {"Permanent Faculty", "Visiting Professor"};

    public static String departmentOfProgram(String program) { return PROGRAM_DEPARTMENT.get(program); }
    public static boolean isProgram(String v) { return PROGRAM_DEPARTMENT.containsKey(v); }
    public static boolean isDepartment(String v) { return java.util.Arrays.asList(DEPARTMENTS).contains(v); }
    public static boolean isRank(String v) { return java.util.Arrays.asList(RANKS).contains(v); }
}
