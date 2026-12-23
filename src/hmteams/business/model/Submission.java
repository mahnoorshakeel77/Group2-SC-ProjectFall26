package hmteams.business.model;

import hmteams.business.util.Formats;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// submission row + submission_file rows + (once graded) the grade row.
public class Submission {
    private final int submissionID, version, assignmentID;
    private final String studentID;
    private final LocalDateTime submittedAt;
    private LocalDateTime loadedSubmittedAt;
    private LocalDateTime loadedGradedAt;
    private final List<String> files;               // submission_file.file_name
    private final List<File> attachmentFiles;
    private final String link;                      // submission.submission_link
    private int marks = -1;                         // grade.obtained_marks (-1 = no grade row yet)
    private String feedback = "";                   // grade.feedback
    private LocalDateTime gradedAt;                 // grade.graded_at

    public Submission(int id, int assignmentID, String studentID, int version, List<String> files, List<File> attachments, String link) {
        this.submissionID=id; this.assignmentID=assignmentID; this.studentID=studentID;
        this.version=version; this.files=new ArrayList<>(files); this.attachmentFiles=new ArrayList<>(attachments);
        this.link = link == null ? "" : link;
        this.submittedAt=LocalDateTime.now();
    }
    public int getSubmissionID(){return submissionID;}
    public int getAssignmentID(){return assignmentID;}
    public String getStudentID(){return studentID;}
    public int getVersion(){return version;}
    public LocalDateTime getSubmittedAt(){return loadedSubmittedAt==null?submittedAt:loadedSubmittedAt;}
    public void setSubmittedAt(LocalDateTime value){ /* timestamp is set by the database when loaded */ this.loadedSubmittedAt=value; }
    public List<String> getFiles(){return files;}
    public List<File> getAttachmentFiles(){return attachmentFiles;}
    public void setAttachmentFiles(List<File> files){attachmentFiles.clear();if(files!=null)attachmentFiles.addAll(files);}
    public String getLink(){return link;}
    public int getMarks(){return marks;}
    public String getFeedback(){return feedback;}
    public LocalDateTime getGradedAt(){return loadedGradedAt==null?gradedAt:loadedGradedAt;}
    public void setGradedAt(LocalDateTime value){loadedGradedAt=value;}
    public void setGrade(int marks,String feedback){this.marks=marks;this.feedback=feedback;this.gradedAt=LocalDateTime.now();}
    // Files and link together, for the screens.
    public String getAttachmentSummary(){
        List<String> parts=new ArrayList<>(files);
        if(!link.isBlank())parts.add("Link: "+link);
        return parts.isEmpty()?"None":String.join(", ",parts);
    }
    @Override public String toString(){return "Submission #"+submissionID+" | "+studentID+" | v"+version+" | "+Formats.dateTime(getSubmittedAt());}
}
