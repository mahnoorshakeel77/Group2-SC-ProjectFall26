package hmteams.ui;

import hmteams.business.model.*;
import hmteams.business.TeacherController;
import javax.swing.*;
import hmteams.business.util.Formats;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;

// Teacher chooses a course first, then works with its Assignments and Course Materials.
public class TeacherPanel extends JPanel {
    private final TeacherController controller; private final User teacher;
    public TeacherPanel(TeacherController controller,User teacher){super(new BorderLayout());this.controller=controller;this.teacher=teacher;showCourses();}

    private void showCourses(){
        removeAll();JPanel page=UiUtil.page();page.add(UiUtil.heading("Courses you teach"),BorderLayout.NORTH);
        DefaultListModel<Course> model=new DefaultListModel<>();for(Course c:controller.coursesForTeacher(teacher.getUserID()))if(c.isActive())model.addElement(c);
        JList<Course> list=new JList<>(model);list.setFont(new Font("SansSerif",Font.PLAIN,15));
        JButton open=UiUtil.button("Open course");open.addActionListener(e->{Course c=list.getSelectedValue();if(c==null){UiUtil.message(this,"Select a course.");return;}showCourse(c);});
        list.addMouseListener(new java.awt.event.MouseAdapter(){public void mouseClicked(java.awt.event.MouseEvent e){if(e.getClickCount()==2)open.doClick();}});
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.LEFT));bottom.setBackground(UiUtil.BACKGROUND);bottom.add(new JLabel("Choose a course to create assignments, upload materials or view submissions."));bottom.add(open);
        page.add(new JScrollPane(list),BorderLayout.CENTER);page.add(bottom,BorderLayout.SOUTH);add(page);revalidate();repaint();
    }

    private void showCourse(Course course){
        removeAll();JPanel page=UiUtil.page();JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);
        top.add(UiUtil.heading(course.getCourseName()+"  |  "+course.getCourseID()),BorderLayout.CENTER);
        JButton back=UiUtil.button("← All courses");back.addActionListener(e->showCourses());top.add(back,BorderLayout.EAST);
        JTabbedPane inner=new JTabbedPane();inner.addTab("Assignments",assignmentsPanel(course));inner.addTab("Course Materials",materialsPanel(course));inner.addTab("Submitted Work",gradingPanel(course));UiUtil.styleTabs(inner);
        page.add(top,BorderLayout.NORTH);page.add(inner,BorderLayout.CENTER);add(page);revalidate();repaint();
    }

    private JPanel assignmentsPanel(Course course){
        JPanel p=UiUtil.page();DefaultListModel<Assignment> model=new DefaultListModel<>();for(Assignment a:controller.assignmentsForCourse(course.getCourseID()))model.addElement(a);
        JList<Assignment> list=new JList<>(model);JTextArea details=UiUtil.readOnlyArea(8);
        list.addListSelectionListener(e->{Assignment a=list.getSelectedValue();if(a!=null)details.setText("Title: "+a.getTitle()+"\nInstructions: "+a.getInstructions()+"\nDeadline: "+Formats.dateTime(a.getDeadline())+"\nMarks: "+a.getTotalMarks()+"\nRecipients: "+a.getRecipients()+"\nReference files: "+a.getReferenceFiles()+"\nReference link: "+(a.getReferenceLink().isBlank()?"None":a.getReferenceLink()));});
        JButton create=UiUtil.button("+ Create assignment");create.addActionListener(e->{createAssignment(course);model.clear();for(Assignment a:controller.assignmentsForCourse(course.getCourseID()))model.addElement(a);});
        JPanel right=new JPanel(new BorderLayout(8,8));right.add(new JScrollPane(details),BorderLayout.CENTER);right.add(create,BorderLayout.SOUTH);
        p.add(UiUtil.heading("Assignments"),BorderLayout.NORTH);p.add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(list),right),BorderLayout.CENTER);return p;
    }

    // Teacher can target every enrolled student or choose a subset.
    private void createAssignment(Course course){
        JTextField title=UiUtil.field(),marks=new JTextField("20",20),link=UiUtil.field();
        JPanel deadline=UiUtil.dateTimePicker(); JTextArea instructions=UiUtil.area(4);
        List<File> files=new ArrayList<>(); DefaultComboBoxModel<File> fileModel=new DefaultComboBoxModel<>();
        JComboBox<File> fileChoice=filePicker(fileModel);
        JPanel form=UiUtil.form();
        JButton attach=UiUtil.button("Attach reference files");attach.addActionListener(e->{try{for(File f:UiUtil.chooseFiles(this)){if(!files.contains(f)){files.add(f);fileModel.addElement(f);}}}catch(Exception ex){UiUtil.error(this,ex);}});
        JButton createDoc=UiUtil.button("Create blank document");createDoc.addActionListener(e->{File f=UiUtil.createDocument(this,"Assignment document");if(f!=null){files.add(f);fileModel.addElement(f);}});
        JPanel fileActions=fileActions(fileChoice,files,fileModel);
        UiUtil.addRow(form,0,"Assignment title (max 50)",title);UiUtil.addRow(form,1,"Instructions (max 500)",new JScrollPane(instructions));
        UiUtil.addRow(form,2,"Reference files (optional)",attach);UiUtil.addRow(form,3,"Create document (optional)",createDoc);
        UiUtil.addRow(form,4,"Choose attached file",fileChoice);UiUtil.addRow(form,5,"File actions",fileActions);
        UiUtil.addRow(form,6,"Reference link (optional, max 255)",link);UiUtil.addRow(form,7,"Total marks (1-999)",marks);UiUtil.addRow(form,8,"Deadline",deadline);
        JPanel recipients=new JPanel();recipients.setLayout(new BoxLayout(recipients,BoxLayout.Y_AXIS));recipients.setBackground(Color.WHITE);
        JRadioButton all=new JRadioButton("Assign to all enrolled students",true), chosen=new JRadioButton("Assign to selected students");
        all.setBackground(Color.WHITE);chosen.setBackground(Color.WHITE);ButtonGroup group=new ButtonGroup();group.add(all);group.add(chosen);recipients.add(all);recipients.add(chosen);
        JPanel studentList=new JPanel();studentList.setLayout(new BoxLayout(studentList,BoxLayout.Y_AXIS));studentList.setBackground(Color.WHITE);
        Map<String,JCheckBox> choices=new LinkedHashMap<>();
        for(String id:course.getStudentIDs()){User u=controller.getUser(id);if(u!=null){JCheckBox cb=new JCheckBox(u.getName()+" ("+id+")");cb.setBackground(Color.WHITE);cb.setEnabled(false);choices.put(id,cb);studentList.add(cb);}}
        JScrollPane studentScroll=new JScrollPane(studentList);studentScroll.setPreferredSize(new Dimension(330,115));recipients.add(studentScroll);
        chosen.addActionListener(e->{for(JCheckBox cb:choices.values())cb.setEnabled(true);});
        all.addActionListener(e->{for(JCheckBox cb:choices.values()){cb.setEnabled(false);cb.setSelected(false);}});
        UiUtil.addRow(form,9,"Assign to",recipients);
        int answer=JOptionPane.showConfirmDialog(this,new JScrollPane(form),"Create assignment",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(answer!=JOptionPane.OK_OPTION)return;
        try{Set<String> selectedIDs=new LinkedHashSet<>();for(Map.Entry<String,JCheckBox> entry:choices.entrySet())if(entry.getValue().isSelected())selectedIDs.add(entry.getKey());
            Assignment a=controller.createAssignment(course.getCourseID(),title.getText(),instructions.getText(),UiUtil.dateTimeValue(deadline),marks.getText(),all.isSelected(),selectedIDs,files,link.getText());
            UiUtil.message(this,"Assignment created successfully.\nTitle: "+a.getTitle()+"\nAssignment ID: "+a.getAssignmentID()+"\nDeadline: "+Formats.dateTime(a.getDeadline())+"\nRecipients: "+a.getRecipients().size());
        }catch(Exception ex){UiUtil.error(this,ex);}
    }

    private JPanel materialsPanel(Course course){
        JPanel p=UiUtil.page();DefaultListModel<CourseMaterial> model=new DefaultListModel<>();for(CourseMaterial m:controller.materialsForCourse(course.getCourseID()))model.addElement(m);
        JList<CourseMaterial> list=new JList<>(model);JTextArea details=UiUtil.readOnlyArea(8);
        list.addListSelectionListener(e->{CourseMaterial m=list.getSelectedValue();if(m!=null)details.setText("Title: "+m.getTitle()+"\nDescription: "+m.getDescription()+"\nUploaded: "+Formats.dateTime(m.getUploadedAt())+"\nFiles: "+m.getFiles()+"\nLink: "+(m.getLink().isBlank()?"None":m.getLink()));});
        JButton viewExisting=UiUtil.button("Open material attachment");viewExisting.addActionListener(e->{CourseMaterial m=list.getSelectedValue();if(m==null){UiUtil.message(this,"Select course material first.");return;}openFileFromList(m.getAttachmentFiles(),"Course material attachments");});
        JButton upload=UiUtil.button("+ Upload course material");upload.addActionListener(e->{uploadMaterial(course);model.clear();for(CourseMaterial m:controller.materialsForCourse(course.getCourseID()))model.addElement(m);});
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));actions.setBackground(UiUtil.BACKGROUND);actions.add(viewExisting);actions.add(upload);
        JPanel right=new JPanel(new BorderLayout(8,8));right.add(new JScrollPane(details),BorderLayout.CENTER);right.add(actions,BorderLayout.SOUTH);
        p.add(UiUtil.heading("Course Materials"),BorderLayout.NORTH);p.add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(list),right),BorderLayout.CENTER);return p;
    }

    // Upload course material with a separate rich-text document editor and file controls.
    private void uploadMaterial(Course course){
        JTextField title=UiUtil.field(),link=UiUtil.field();JTextArea description=UiUtil.area(3);
        List<File> attached=new ArrayList<>();DefaultComboBoxModel<File> fileModel=new DefaultComboBoxModel<>();JComboBox<File> fileChoice=filePicker(fileModel);
        JPanel form=UiUtil.form();JButton choose=UiUtil.button("Choose file(s)");choose.addActionListener(e->{try{for(File f:UiUtil.chooseFiles(this)){if(!attached.contains(f)){attached.add(f);fileModel.addElement(f);}}}catch(Exception ex){UiUtil.error(this,ex);}});
        JButton blank=UiUtil.button("Create blank document");blank.addActionListener(e->{File f=UiUtil.createDocument(this,"Course material document");if(f!=null){attached.add(f);fileModel.addElement(f);}});
        UiUtil.addRow(form,0,"Title (required, max 50)",title);UiUtil.addRow(form,1,"Description (optional, max 300)",new JScrollPane(description));
        UiUtil.addRow(form,2,"Upload from computer",choose);UiUtil.addRow(form,3,"Blank document (optional)",blank);
        UiUtil.addRow(form,4,"Select attached file",fileChoice);UiUtil.addRow(form,5,"File actions",fileActions(fileChoice,attached,fileModel));UiUtil.addRow(form,6,"Add a link (optional, max 255)",link);
        int answer=JOptionPane.showConfirmDialog(this,new JScrollPane(form),"Upload course material",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);if(answer!=JOptionPane.OK_OPTION)return;
        try{CourseMaterial m=controller.uploadMaterial(course.getCourseID(),title.getText(),description.getText(),link.getText(),attached);UiUtil.message(this,"Course material uploaded successfully.\nTitle: "+m.getTitle()+"\nCourse: "+course.getCourseName()+"\nStudents registered in this course have been notified.");}catch(Exception ex){UiUtil.error(this,ex);}
    }

    private JComboBox<File> filePicker(DefaultComboBoxModel<File> model){
        JComboBox<File> combo=new JComboBox<>(model);combo.setRenderer(new DefaultListCellRenderer(){public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean selected,boolean focus){super.getListCellRendererComponent(l,v,i,selected,focus);setText(v instanceof File?((File)v).getName():"Select a file");return this;}});return combo;
    }
    private JPanel fileActions(JComboBox<File> picker,List<File> files,DefaultComboBoxModel<File> model){
        JPanel panel=new JPanel(new FlowLayout(FlowLayout.LEFT));panel.setBackground(Color.WHITE);
        JButton view=UiUtil.button("View selected file"),remove=UiUtil.button("Remove selected file");
        view.addActionListener(e->{File f=(File)picker.getSelectedItem();if(f==null){UiUtil.message(this,"Select an attached file first.");return;}UiUtil.openAttachment(this,f);});
        remove.addActionListener(e->{File f=(File)picker.getSelectedItem();if(f==null){UiUtil.message(this,"Select an attached file first.");return;}files.remove(f);model.removeElement(f);});
        panel.add(view);panel.add(remove);return panel;
    }
    private void openFileFromList(List<File> files,String title){
        if(files==null||files.isEmpty()){UiUtil.message(this,"No original attachments are available.");return;}
        Object selected=JOptionPane.showInputDialog(this,"Choose a file to open:",title,JOptionPane.PLAIN_MESSAGE,null,files.toArray(),files.get(0));
        if(selected instanceof File)UiUtil.openAttachment(this,(File)selected);
    }

    private JPanel gradingPanel(Course course){
        JPanel p=UiUtil.page();JComboBox<Assignment> assignments=new JComboBox<>();for(Assignment a:controller.assignmentsForCourse(course.getCourseID()))assignments.addItem(a);
        DefaultListModel<Submission> model=new DefaultListModel<>();JList<Submission> list=new JList<>(model);JTextArea details=UiUtil.readOnlyArea(10);JTextField marks=UiUtil.field();JTextArea feedback=UiUtil.area(3);
        Map<String,User> students=new HashMap<>();JButton load=UiUtil.button("Load submissions");load.addActionListener(e->{model.clear();Assignment a=(Assignment)assignments.getSelectedItem();if(a!=null)for(Submission sub:controller.submissionsForAssignment(a.getAssignmentID()))model.addElement(sub);});
        list.setCellRenderer(new DefaultListCellRenderer(){public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){super.getListCellRendererComponent(l,v,i,s,f);if(v instanceof Submission){Submission sub=(Submission)v;User u=students.computeIfAbsent(sub.getStudentID(),controller::getUser);setText((u==null?sub.getStudentID():u.getName())+" - v"+sub.getVersion()+" - "+Formats.dateTime(sub.getSubmittedAt()));}return this;}});
        list.addListSelectionListener(e->{Submission sub=list.getSelectedValue();if(sub!=null){User u=students.computeIfAbsent(sub.getStudentID(),controller::getUser);Assignment a=(Assignment)assignments.getSelectedItem();details.setText("Assignment: "+(a==null?"":a.getTitle())+"\nStudent: "+(u==null?sub.getStudentID():u.getName())+" ("+sub.getStudentID()+")\nSubmission ID: "+sub.getSubmissionID()+"\nVersion: "+sub.getVersion()+"\nSubmitted: "+Formats.dateTime(sub.getSubmittedAt())+"\nFiles and link: "+sub.getAttachmentSummary()+"\nCurrent marks: "+(sub.getMarks()<0?"Not graded":sub.getMarks())+"\nFeedback: "+sub.getFeedback());}});
        JButton openFiles=UiUtil.button("Open submitted attachment");openFiles.addActionListener(e->{Submission sub=list.getSelectedValue();if(sub==null){UiUtil.message(this,"Select a submission first.");return;}openFileFromList(sub.getAttachmentFiles(),"Submitted attachments");});
        JButton grade=UiUtil.button("Save marks and feedback");grade.addActionListener(e->{try{Submission sub=list.getSelectedValue();if(sub==null)throw new IllegalArgumentException("Select a submission.");controller.grade(sub.getSubmissionID(),marks.getText(),feedback.getText());UiUtil.message(this,"Grade saved and made available to the student.");load.doClick();}catch(Exception ex){UiUtil.error(this,ex);}});
        JPanel right=UiUtil.form();UiUtil.addRow(right,0,"Full submission details",new JScrollPane(details));UiUtil.addRow(right,1,"Obtained marks (0 to total)",marks);UiUtil.addRow(right,2,"Feedback (max 200)",new JScrollPane(feedback));UiUtil.addRow(right,3,"",openFiles);UiUtil.addRow(right,4,"",grade);
        JPanel top=new JPanel();top.setBackground(UiUtil.BACKGROUND);top.add(new JLabel("Assignment"));top.add(assignments);top.add(load);
        p.add(top,BorderLayout.NORTH);p.add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(list),right),BorderLayout.CENTER);return p;
    }

}
