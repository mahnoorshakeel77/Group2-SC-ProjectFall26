package hmteams.business.model;

import hmteams.business.util.Formats;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// assignment row + assignment_recipient rows + assignment_file rows.
public class Assignment {
    private final int assignmentID;
    private final String courseID;
    private final String title, instructions;
    private final LocalDateTime deadline;
    private final int totalMarks;
    private final Set<String> recipients = new LinkedHashSet<>();            // assignment_recipient.student_id
    private final List<String> referenceFiles = new ArrayList<>();           // assignment_file.file_name
    private final List<java.io.File> referenceAttachments = new ArrayList<>();
    private final String referenceLink;                                      // assignment.reference_link

    public Assignment(int id, String courseID, String title, String instructions, LocalDateTime deadline,
                      int totalMarks, Set<String> recipients, List<String> files, String link) {
        this.assignmentID = id; this.courseID = courseID; this.title = title;
        this.instructions = instructions; this.deadline = deadline; this.totalMarks = totalMarks;
        this.recipients.addAll(recipients);
        if (files != null) this.referenceFiles.addAll(files);
        this.referenceLink = link == null ? "" : link;
    }
    public List<String> getReferenceFiles() { return referenceFiles; }
    public List<java.io.File> getReferenceAttachments() { return referenceAttachments; }
    public void setReferenceAttachments(List<java.io.File> files) { referenceAttachments.clear(); if(files!=null) referenceAttachments.addAll(files); }
    public String getReferenceLink() { return referenceLink; }
    public int getAssignmentID() { return assignmentID; }
    public String getCourseID() { return courseID; }
    public String getTitle() { return title; }
    public String getInstructions() { return instructions; }
    public LocalDateTime getDeadline() { return deadline; }
    public int getTotalMarks() { return totalMarks; }
    public Set<String> getRecipients() { return recipients; }
    @Override public String toString() { return assignmentID + " - " + title + " (due " + Formats.dateTime(deadline) + ")"; }
}
