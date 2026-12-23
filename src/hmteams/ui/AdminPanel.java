//UI for administrator functions: manage users and courses

package hmteams.ui; //belongs to UI package

import hmteams.business.model.*; //imports all classes from model package
import hmteams.business.AdminController;
import javax.swing.*; //imports all classes from javax.swing package
import java.awt.*;  //for interface layout and design 
import java.util.Map;
import java.util.LinkedHashMap;

// Administrator maintains user records, courses, teacher assignments and student registrations.
public class AdminPanel extends JPanel {  //a public class AdminPanel that extends JPanel, which is a Swing component for creating a panel in UI
    private final AdminController controller;
    public AdminPanel(AdminController controller){super(new BorderLayout());this.controller=controller;JTabbedPane records=new JTabbedPane();
        records.addTab("Students",userManager(Role.STUDENT));records.addTab("Teachers",userManager(Role.TEACHER));records.addTab("Courses",courseManager());
        UiUtil.styleTabs(records);add(records,BorderLayout.CENTER);}

    private JPanel userManager(Role role){
        JPanel page=UiUtil.page();DefaultListModel<User> model=new DefaultListModel<>();JList<User> list=new JList<>(model);
        // Keep the actual User objects in the list so selection works for update/delete.
        refreshUsers(model,role);
        JTextField id=UiUtil.field(),name=UiUtil.field(),email=UiUtil.field(),password=UiUtil.field(),contact=UiUtil.field();
        JSpinner dob=UiUtil.datePicker(); JComboBox<String> semester=new JComboBox<>(new String[]{"1","2","3","4","5","6","7","8"});
        JComboBox<String> program=new JComboBox<>(Catalog.PROGRAMS);
        JComboBox<String> department=new JComboBox<>(Catalog.DEPARTMENTS);
        // A student's department comes from the program they choose, so it is shown but not edited.
        JTextField studentDept=UiUtil.field();studentDept.setEditable(false);studentDept.setText(Catalog.departmentOfProgram((String)program.getSelectedItem()));
        program.addActionListener(e->studentDept.setText(Catalog.departmentOfProgram((String)program.getSelectedItem())));
        JComboBox<String> rank=new JComboBox<>(Catalog.RANKS);
        JComboBox<Course> teacherCourse=new JComboBox<>();
        JPanel studentCourses=new JPanel(); studentCourses.setLayout(new BoxLayout(studentCourses,BoxLayout.Y_AXIS)); studentCourses.setBackground(Color.WHITE);
        Map<String,JCheckBox> courseChecks=new LinkedHashMap<>();
        Runnable loadCourses=()->{
            teacherCourse.removeAllItems();teacherCourse.addItem(null);studentCourses.removeAll();courseChecks.clear();
            for(Course c:controller.getCourses()) if(c.isActive()) { teacherCourse.addItem(c); JCheckBox cb=new JCheckBox(c.toString()); cb.setBackground(Color.WHITE); courseChecks.put(c.getCourseID(),cb); studentCourses.add(cb); }
            studentCourses.revalidate();studentCourses.repaint();
        };
        loadCourses.run();
        // Reload when the tab is opened again, so new or removed courses are shown.
        page.addComponentListener(new java.awt.event.ComponentAdapter(){@Override public void componentShown(java.awt.event.ComponentEvent e){loadCourses.run();list.clearSelection();}});
        JPanel form=UiUtil.form();int row=0;UiUtil.addRow(form,row++,role==Role.STUDENT?"Student ID (11 digits)":"Teacher ID (1-6 digits)",id);UiUtil.addRow(form,row++,"Full name",name);UiUtil.addRow(form,row++,"Email",email);UiUtil.addRow(form,row++,"Password (6-20 letters/digits)",password);
        if(role==Role.STUDENT){UiUtil.addRow(form,row++,"Date of birth",dob);UiUtil.addRow(form,row++,"Contact",contact);UiUtil.addRow(form,row++,"Semester (1-8)",semester);UiUtil.addRow(form,row++,"Program",program);UiUtil.addRow(form,row++,"Department (from program)",studentDept);UiUtil.addRow(form,row++,"Enrolled courses",new JScrollPane(studentCourses));}else{UiUtil.addRow(form,row++,"Contact",contact);UiUtil.addRow(form,row++,"Rank",rank);UiUtil.addRow(form,row++,"Department",department);UiUtil.addRow(form,row++,"Assigned course",teacherCourse);}
        JButton add=UiUtil.button("Add record");add.addActionListener(e->{try{if(role==Role.STUDENT)controller.addStudent(id.getText(),name.getText(),email.getText(),password.getText(),new java.text.SimpleDateFormat("dd/MM/yyyy").format((java.util.Date)dob.getValue()),contact.getText(),(String)semester.getSelectedItem(),(String)program.getSelectedItem());else controller.addTeacher(id.getText(),name.getText(),email.getText(),password.getText(),contact.getText(),(String)rank.getSelectedItem(),(String)department.getSelectedItem());refreshUsers(model,role);assignCourses(role,id.getText().trim(),teacherCourse,courseChecks);UiUtil.message(this,"Record added and course selections saved.");}catch(Exception ex){UiUtil.error(this,ex);}});
        JButton update=UiUtil.button("Update selected record");update.addActionListener(e->{try{User u=list.getSelectedValue();if(u==null)throw new IllegalArgumentException("Select a record from the list.");if(role==Role.STUDENT)controller.updateStudent(u.getUserID(),name.getText(),email.getText(),password.getText(),new java.text.SimpleDateFormat("dd/MM/yyyy").format((java.util.Date)dob.getValue()),contact.getText(),(String)semester.getSelectedItem(),(String)program.getSelectedItem());else controller.updateTeacher(u.getUserID(),name.getText(),email.getText(),password.getText(),contact.getText(),(String)rank.getSelectedItem(),(String)department.getSelectedItem());assignCourses(role,u.getUserID(),teacherCourse,courseChecks);refreshUsers(model,role);UiUtil.message(this,"Record updated and course selections saved.");}catch(Exception ex){UiUtil.error(this,ex);}});
        JButton deactivate=UiUtil.button("Delete / deactivate");deactivate.addActionListener(e->{try{User u=list.getSelectedValue();if(u==null)throw new IllegalArgumentException("Select a record.");controller.deactivate(u.getUserID());refreshUsers(model,role);UiUtil.message(this,"Record marked inactive. Its previous data is retained.");}catch(Exception ex){UiUtil.error(this,ex);}});
        JButton reactivate=UiUtil.button("Reactivate");reactivate.addActionListener(e->{try{User u=list.getSelectedValue();if(u==null)throw new IllegalArgumentException("Select a record.");controller.activate(u.getUserID());refreshUsers(model,role);UiUtil.message(this,"Record reactivated. Re-assign courses if needed.");}catch(Exception ex){UiUtil.error(this,ex);}});
        JButton newRecord=UiUtil.button("＋ New record");newRecord.addActionListener(e->{list.clearSelection();id.setText("");name.setText("");email.setText("");password.setText("");contact.setText("");dob.setValue(new java.util.Date());semester.setSelectedIndex(0);program.setSelectedIndex(0);studentDept.setText(Catalog.departmentOfProgram((String)program.getSelectedItem()));department.setSelectedIndex(0);rank.setSelectedIndex(0);teacherCourse.setSelectedIndex(0);for(JCheckBox cb:courseChecks.values())cb.setSelected(false);});
        list.addListSelectionListener(e->{User u=list.getSelectedValue();if(u!=null){id.setText(u.getUserID());name.setText(u.getName());email.setText(u.getEmail());password.setText("");teacherCourse.setSelectedIndex(0);if(u instanceof Student){Student st=(Student)u;dob.setValue(java.sql.Date.valueOf(st.getDob()));contact.setText(st.getContact());semester.setSelectedItem(String.valueOf(st.getSemester()));program.setSelectedItem(st.getProgram());studentDept.setText(st.getDepartment());}else if(u instanceof Teacher){Teacher t=(Teacher)u;contact.setText(t.getContact());rank.setSelectedItem(t.getRank());department.setSelectedItem(t.getDepartment());for(int i=0;i<teacherCourse.getItemCount();i++){Course c=teacherCourse.getItemAt(i);if(c!=null&&u.getUserID().equals(c.getTeacherID()))teacherCourse.setSelectedItem(c);}}if(u instanceof Student){for(Map.Entry<String,JCheckBox> entry:courseChecks.entrySet()){Course c=findCourse(entry.getKey());entry.getValue().setSelected(c!=null&&c.getStudentIDs().contains(u.getUserID()));}}}});
        JPanel buttons=new JPanel();buttons.setBackground(UiUtil.BACKGROUND);buttons.add(newRecord);buttons.add(add);buttons.add(update);buttons.add(deactivate);buttons.add(reactivate);
        JPanel right=new JPanel(new BorderLayout());right.add(new JScrollPane(form),BorderLayout.CENTER);right.add(buttons,BorderLayout.SOUTH);
        page.add(UiUtil.heading(role==Role.STUDENT?"Student records":"Teacher records"),BorderLayout.NORTH);page.add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(list),right),BorderLayout.CENTER);return page;
    }
    private Course findCourse(String id){for(Course c:controller.getCourses())if(c.getCourseID().equals(id))return c;return null;}
    private void assignCourses(Role role,String userId,JComboBox<Course> teacherCourse,Map<String,JCheckBox> courseChecks){
        if(role==Role.TEACHER){Course c=(Course)teacherCourse.getSelectedItem();if(c!=null)controller.assignTeacher(c.getCourseID(),userId);}
        else if(role==Role.STUDENT){for(Map.Entry<String,JCheckBox> entry:courseChecks.entrySet()){Course c=findCourse(entry.getKey());if(c==null)continue;boolean enrolled=c.getStudentIDs().contains(userId);if(entry.getValue().isSelected()&&!enrolled)controller.registerStudent(c.getCourseID(),userId);else if(!entry.getValue().isSelected()&&enrolled)controller.removeStudentRegistration(c.getCourseID(),userId);}}
    }
    private void refreshUsers(DefaultListModel<User> model,Role role){model.clear();for(User u:controller.usersByRole(role))model.addElement(u);}

    private JPanel courseManager(){
        JPanel page=UiUtil.page();DefaultListModel<Course> model=new DefaultListModel<>();JList<Course> list=new JList<>(model);refreshCourses(model);
        JTextField id=UiUtil.field(),name=UiUtil.field();JTextArea description=UiUtil.area(4);JPanel form=UiUtil.form();
        UiUtil.addRow(form,0,"Course ID (unique)",id);UiUtil.addRow(form,1,"Course name",name);UiUtil.addRow(form,2,"Description",new JScrollPane(description));
        JButton add=UiUtil.button("Add course");add.addActionListener(e->{try{controller.addCourse(id.getText(),name.getText(),description.getText());refreshCourses(model);UiUtil.message(this,"Course added.");}catch(Exception ex){UiUtil.error(this,ex);}});
        JButton update=UiUtil.button("Update course");update.addActionListener(e->{try{Course c=list.getSelectedValue();if(c==null)throw new IllegalArgumentException("Select a course.");controller.updateCourse(c.getCourseID(),name.getText(),description.getText());refreshCourses(model);UiUtil.message(this,"Course updated.");}catch(Exception ex){UiUtil.error(this,ex);}});
        JButton deactivate=UiUtil.button("Delete / deactivate");deactivate.addActionListener(e->{try{Course c=list.getSelectedValue();if(c==null)throw new IllegalArgumentException("Select a course.");controller.deactivateCourse(c.getCourseID());refreshCourses(model);UiUtil.message(this,"Course marked inactive; its previous data is retained.");}catch(Exception ex){UiUtil.error(this,ex);}});
        JButton newCourse=UiUtil.button("＋ New course");newCourse.addActionListener(e->{list.clearSelection();id.setText("");name.setText("");description.setText("");});
        list.addListSelectionListener(e->{Course c=list.getSelectedValue();if(c!=null){id.setText(c.getCourseID());name.setText(c.getCourseName());description.setText(c.getCourseDescription());}});
        JPanel buttons=new JPanel();buttons.setBackground(UiUtil.BACKGROUND);buttons.add(newCourse);buttons.add(add);buttons.add(update);buttons.add(deactivate);JPanel right=new JPanel(new BorderLayout());right.add(new JScrollPane(form));right.add(buttons,BorderLayout.SOUTH);
        page.add(UiUtil.heading("Course records"),BorderLayout.NORTH);page.add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(list),right));return page;
    }
    private void refreshCourses(DefaultListModel<Course> model){model.clear();for(Course c:controller.getCourses())model.addElement(c);}

}
