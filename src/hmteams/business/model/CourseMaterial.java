package hmteams.business.model;

import hmteams.business.util.Formats;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// course_material row + its rows in course_material_file.
public class CourseMaterial {
    private final int id;                     // course_material.material_id
    private final String courseID, title, description, link;
    private final LocalDateTime uploadedAt;
    private LocalDateTime databaseUploadedAt;   // course_material.uploaded_at
    private final List<String> files;         // course_material_file.file_name
    private final List<java.io.File> attachmentFiles = new ArrayList<>();

    public CourseMaterial(int id, String courseID, String title, String description, String link, List<String> files) {
        this.id=id; this.courseID=courseID; this.title=title; this.description=description;
        this.link=link; this.files=new ArrayList<>(files);
        this.uploadedAt=LocalDateTime.now();
    }
    public int getId(){return id;}
    public String getCourseID(){return courseID;}
    public String getTitle(){return title;}
    public String getDescription(){return description;}
    public String getLink(){return link;}
    public LocalDateTime getUploadedAt(){return databaseUploadedAt==null?uploadedAt:databaseUploadedAt;}
    public void setUploadedAt(LocalDateTime value){databaseUploadedAt=value;}
    public List<String> getFiles(){return files;}
    public List<java.io.File> getAttachmentFiles(){return attachmentFiles;}
    public void setAttachmentFiles(List<java.io.File> attachments){attachmentFiles.clear();if(attachments!=null)attachmentFiles.addAll(attachments);}
    @Override public String toString(){return title+" — "+Formats.date(getUploadedAt().toLocalDate());}
}
