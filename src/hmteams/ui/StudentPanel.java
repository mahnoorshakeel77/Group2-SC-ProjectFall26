package hmteams.ui;

import hmteams.business.model.*;
import hmteams.business.StudentController;
import javax.swing.*;
import hmteams.business.util.Formats;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;

// Student starts with registered courses. Selecting a course opens its Materials and Assignments tabs.
public class StudentPanel extends JPanel {
    private final StudentController controller; private final User student;
    public StudentPanel(StudentController controller,User student){super(new BorderLayout());this.controller=controller;this.student=student;showCourses();}

    private void showCourses(){
        removeAll(); JPanel page=UiUtil.page(); page.add(UiUtil.heading("My Courses"),BorderLayout.NORTH);
        DefaultListModel<Course> model=new DefaultListModel<>(); for(Course c:controller.coursesForStudent(student.getUserID()))model.addElement(c);
        JList<Course> list=new JList<>(model);list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);list.setFont(new Font("SansSerif",Font.PLAIN,15));
        list.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JLabel hint=new JLabel("Select one of your registered courses to view its materials and assignments.");
        JButton open=UiUtil.button("Open course"); open.addActionListener(e->{Course c=list.getSelectedValue();if(c==null){UiUtil.message(this,"Please select a course.");return;}showCourse(c);});
        list.addMouseListener(new java.awt.event.MouseAdapter(){public void mouseClicked(java.awt.event.MouseEvent e){if(e.getClickCount()==2)open.doClick();}});
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.LEFT));bottom.setBackground(UiUtil.BACKGROUND);bottom.add(hint);bottom.add(open);
        page.add(new JScrollPane(list),BorderLayout.CENTER);page.add(bottom,BorderLayout.SOUTH);add(page,BorderLayout.CENTER);revalidate();repaint();
    }

    private void showCourse(Course course){
        removeAll(); JPanel page=UiUtil.page();
        JPanel title=new JPanel(new BorderLayout());title.setOpaque(false);JLabel h=UiUtil.heading(course.getCourseName()+"  |  "+course.getCourseID());
        JButton back=UiUtil.button("← All courses");back.addActionListener(e->showCourses());title.add(h,BorderLayout.CENTER);title.add(back,BorderLayout.EAST);
        JTabbedPane inner=new JTabbedPane();inner.addTab("Course Materials",materialsPanel(course));inner.addTab("Assignments",assignmentsPanel(course));UiUtil.styleTabs(inner);
        page.add(title,BorderLayout.NORTH);page.add(inner,BorderLayout.CENTER);add(page,BorderLayout.CENTER);revalidate();repaint();
    }

    private JPanel materialsPanel(Course course){
        JPanel p=UiUtil.page();DefaultListModel<CourseMaterial> model=new DefaultListModel<>();for(CourseMaterial m:controller.materialsForCourse(course.getCourseID()))model.addElement(m);
        JList<CourseMaterial> list=new JList<>(model);JTextArea details=UiUtil.readOnlyArea(12);
        list.addListSelectionListener(e->{CourseMaterial m=list.getSelectedValue();if(m!=null)details.setText("Title: "+m.getTitle()+"\nDescription: "+m.getDescription()+"\nUploaded: "+Formats.dateTime(m.getUploadedAt())+"\nFiles: "+m.getFiles()+"\nLink: "+(m.getLink().isBlank()?"None":m.getLink()));});
        p.add(UiUtil.heading("Materials for this course"),BorderLayout.NORTH);p.add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(list),new JScrollPane(details)),BorderLayout.CENTER);return p;
    }

    private JPanel assignmentsPanel(Course course){
        JPanel p=UiUtil.page();DefaultListModel<Assignment> model=new DefaultListModel<>();
        for(Assignment a:controller.assignmentsForCourse(course.getCourseID()))if(a.getRecipients().contains(student.getUserID()))model.addElement(a);
        JList<Assignment> list=new JList<>(model);list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTextArea details=UiUtil.readOnlyArea(8);JButton open=UiUtil.button("Open selected assignment");
        list.addListSelectionListener(e->{Assignment a=list.getSelectedValue();if(a!=null)showAssignmentDetails(a,details);});
        open.addActionListener(e->{Assignment a=list.getSelectedValue();if(a==null){UiUtil.message(this,"Select an assignment first.");return;}openSubmission(a,details);});
        JPanel right=new JPanel(new BorderLayout(8,8));right.add(new JScrollPane(details),BorderLayout.CENTER);right.add(open,BorderLayout.SOUTH);
        p.add(UiUtil.heading("Assignments for this course"),BorderLayout.NORTH);p.add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(list),right),BorderLayout.CENTER);return p;
    }


    private void showAssignmentDetails(Assignment assignment,JTextArea details){
        StringBuilder text=new StringBuilder("Assignment: ").append(assignment.getTitle())
                .append("\nInstructions: ").append(assignment.getInstructions())
                .append("\nDeadline: ").append(Formats.dateTime(assignment.getDeadline()))
                .append("\nTotal marks: ").append(assignment.getTotalMarks())
                .append("\nReference files: ").append(assignment.getReferenceFiles().isEmpty()?"None":assignment.getReferenceFiles())
                .append("\nReference link: ").append(assignment.getReferenceLink().isBlank()?"None":assignment.getReferenceLink());
        List<Submission> submissions=controller.submissionsForStudent(student.getUserID(),assignment.getAssignmentID());
        if(!submissions.isEmpty()){
            Submission latest=submissions.get(submissions.size()-1);
            text.append("\n\n--- Your latest submission ---")
                .append("\nStatus: Submitted")
                .append("\nSubmission ID: ").append(latest.getSubmissionID())
                .append("\nVersion: ").append(latest.getVersion())
                .append("\nSubmitted on: ").append(Formats.dateTime(latest.getSubmittedAt()))
                .append("\nFiles and link: ").append(latest.getAttachmentSummary())
                .append("\nMarks: ").append(latest.getMarks()<0?"Not graded":latest.getMarks())
                .append("\nTeacher feedback: ").append(latest.getFeedback().isBlank()?"No feedback yet":latest.getFeedback());
        } else text.append("\n\nSubmission status: Not submitted yet.");
        details.setText(text.toString());
    }

    // Submission attachments are managed one at a time through the selection list.
    private void openSubmission(Assignment assignment,JTextArea assignmentDetails){
        List<File> files=new ArrayList<>();
        JTextField link=UiUtil.field(); JLabel fileLabel=new JLabel("No files attached");
        DefaultComboBoxModel<File> attachmentModel=new DefaultComboBoxModel<>();
        JComboBox<File> attachmentChoice=new JComboBox<>(attachmentModel);
        attachmentChoice.setRenderer(new DefaultListCellRenderer(){public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){super.getListCellRendererComponent(l,v,i,s,f);setText(v instanceof File?((File)v).getName():"Select an attached file");return this;}});
        JPanel form=UiUtil.form();
        JButton device=UiUtil.button("Attach files from device"); device.addActionListener(e->{try{for(File f:UiUtil.chooseFiles(this)){files.add(f);attachmentModel.addElement(f);}fileLabel.setText(files.size()+" file(s) attached");}catch(Exception ex){UiUtil.error(this,ex);}});
        JButton document=UiUtil.button("Create blank document"); document.addActionListener(e->{File f=UiUtil.createDocument(this,"Student assignment document");if(f!=null){files.add(f);attachmentModel.addElement(f);fileLabel.setText(files.size()+" file(s) attached");}});
        JButton camera=UiUtil.button("Open camera"); camera.addActionListener(e->UiUtil.message(this,"Camera capture is not available in this desktop prototype. You can choose an existing photo from your device."));
        JButton pictures=UiUtil.button("Pictures from device"); pictures.addActionListener(e->{try{for(File f:UiUtil.choosePhotos(this)){files.add(f);attachmentModel.addElement(f);}fileLabel.setText(files.size()+" file(s) attached");}catch(Exception ex){UiUtil.error(this,ex);}});
        UiUtil.addRow(form,0,"Attach files",device); UiUtil.addRow(form,1,"Blank document",document);
        JPanel photoButtons=new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));photoButtons.setBackground(Color.WHITE);photoButtons.add(camera);photoButtons.add(pictures);
        UiUtil.addRow(form,2,"Add photos",photoButtons); UiUtil.addRow(form,3,"Attachments",fileLabel);
        UiUtil.addRow(form,4,"Select attached file",attachmentChoice);
        JButton view=UiUtil.button("View selected file"), delete=UiUtil.button("Delete selected file");
        view.addActionListener(e->{File f=(File)attachmentChoice.getSelectedItem();if(f==null){UiUtil.message(this,"Select an attached file first.");return;}UiUtil.openAttachment(this,f);});
        delete.addActionListener(e->{File f=(File)attachmentChoice.getSelectedItem();if(f==null){UiUtil.message(this,"Select an attached file first.");return;}files.remove(f);attachmentModel.removeElement(f);fileLabel.setText(files.size()+" file(s) attached");});
        JPanel fileActions=new JPanel(new FlowLayout(FlowLayout.LEFT));fileActions.setBackground(Color.WHITE);fileActions.add(view);fileActions.add(delete);
        UiUtil.addRow(form,5,"File actions",fileActions);UiUtil.addRow(form,6,"Assignment link (optional, max 255)",link);

        JDialog dialog=new JDialog(SwingUtilities.getWindowAncestor(this),"Assignment submission",Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(8,8));JLabel heading=new JLabel("Submit: "+assignment.getTitle());heading.setBorder(BorderFactory.createEmptyBorder(10,12,0,12));dialog.add(heading,BorderLayout.NORTH);dialog.add(new JScrollPane(form),BorderLayout.CENTER);
        JButton submit=UiUtil.button("Submit assignment"),history=UiUtil.button("Submission history"),close=UiUtil.button("Close");
        submit.addActionListener(e->{try{if(!link.getText().isBlank()&&!link.getText().matches("https?://[^\\s]+"))throw new IllegalArgumentException("Enter a valid URL beginning with http:// or https://.");Submission sub=controller.submitAssignment(assignment.getAssignmentID(),student.getUserID(),files,link.getText());showAssignmentDetails(assignment,assignmentDetails);UiUtil.message(dialog,"Submitted successfully!\nAssignment: "+assignment.getTitle()+"\nSubmission ID: "+sub.getSubmissionID()+"\nVersion: "+sub.getVersion()+"\nDate/time: "+Formats.dateTime(sub.getSubmittedAt())+"\nFiles and link: "+sub.getAttachmentSummary());dialog.dispose();}catch(Exception ex){UiUtil.error(dialog,ex);}});
        history.addActionListener(e->{StringBuilder b=new StringBuilder();for(Submission sub:controller.submissionsForStudent(student.getUserID(),assignment.getAssignmentID()))b.append(sub).append("\n").append(sub.getAttachmentSummary()).append("\n\n");UiUtil.message(dialog,b.length()==0?"No previous submissions.":b.toString());});
        close.addActionListener(e->dialog.dispose());JPanel buttons=new JPanel();buttons.add(submit);buttons.add(history);buttons.add(close);dialog.add(buttons,BorderLayout.SOUTH);
        dialog.setSize(760,610);dialog.setLocationRelativeTo(this);dialog.setVisible(true);
    }

}
