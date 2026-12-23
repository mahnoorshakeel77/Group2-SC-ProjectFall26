package hmteams.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;
import javax.swing.text.*;
import javax.swing.text.rtf.RTFEditorKit;
import java.io.*;

// Shared colours and small UI helpers keep all screens consistent and easy to edit.
public class UiUtil {
    public static final Color PINK = new Color(250, 224, 234);
    public static final Color PINK_DARK = new Color(190, 91, 130);
    public static final Color BACKGROUND = new Color(255, 249, 252);
    public static final Color TEXT = new Color(55, 48, 52);

    public static JPanel page() { JPanel p=new JPanel(new BorderLayout(12,12)); p.setBackground(BACKGROUND); p.setBorder(new EmptyBorder(18,20,18,20)); return p; }
    public static JLabel heading(String text) { JLabel l=new JLabel(text); l.setFont(new Font("SansSerif",Font.BOLD,19)); l.setForeground(TEXT); l.setBorder(new EmptyBorder(0,0,10,0)); return l; }
    public static JPanel form() { JPanel p=new JPanel(new GridBagLayout()); p.setBackground(Color.WHITE); p.setBorder(new EmptyBorder(16,16,16,16)); return p; }
    public static void addRow(JPanel p,int y,String label,JComponent field) {
        GridBagConstraints c=new GridBagConstraints(); c.insets=new Insets(7,7,7,7); c.anchor=GridBagConstraints.WEST;
        c.gridx=0;c.gridy=y;c.weightx=0;c.fill=GridBagConstraints.NONE; JLabel l=new JLabel(label); l.setForeground(TEXT); p.add(l,c);
        c.gridx=1;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;p.add(field,c);
    }
    public static JTextField field(){ JTextField f=new JTextField(24); f.setFont(new Font("SansSerif",Font.PLAIN,13)); return f; }
    public static JTextArea area(int rows){ JTextArea a=new JTextArea(rows,24);a.setLineWrap(true);a.setWrapStyleWord(true);a.setFont(new Font("SansSerif",Font.PLAIN,13));return a; }
    public static JTextArea readOnlyArea(int rows){ JTextArea a=area(rows);a.setEditable(false);a.setBackground(Color.WHITE);a.setBorder(new EmptyBorder(10,10,10,10));return a; }
    public static JButton button(String text){ JButton b=new JButton(text);b.setFocusPainted(false);b.setBackground(PINK);b.setForeground(TEXT);b.setFont(new Font("SansSerif",Font.BOLD,12));return b; }
    public static void styleTabs(JTabbedPane tabs){ tabs.setFont(new Font("SansSerif",Font.BOLD,12)); }
    public static void message(Component parent,String msg){JOptionPane.showMessageDialog(parent,msg,"H&M Teams",JOptionPane.INFORMATION_MESSAGE);}
    public static void error(Component parent,Exception e){JOptionPane.showMessageDialog(parent,e.getMessage(),"Please check your input",JOptionPane.ERROR_MESSAGE);}

    // File selection checks the SRS 2 MB limit and common document formats.
    public static List<File> chooseFiles(Component parent){ return chooseFiles(parent,false); }
    // Photo selection uses image files; a live camera connection is outside this Swing prototype.
    public static List<File> choosePhotos(Component parent){ return chooseFiles(parent,true); }
    private static List<File> chooseFiles(Component parent,boolean photos){
        JFileChooser chooser=new JFileChooser();chooser.setMultiSelectionEnabled(true);
        chooser.setDialogTitle(photos?"Choose photo(s)":"Choose file(s)");
        if(chooser.showOpenDialog(parent)!=JFileChooser.APPROVE_OPTION)return new ArrayList<>();
        List<File> result=new ArrayList<>();
        for(File f:chooser.getSelectedFiles()){
            String n=f.getName().toLowerCase();
            if(f.length()>2L*1024*1024)throw new IllegalArgumentException(f.getName()+" exceeds the 2 MB limit.");
            boolean image=n.endsWith(".png")||n.endsWith(".jpg")||n.endsWith(".jpeg")||n.endsWith(".gif");
            boolean document=n.endsWith(".pdf")||n.endsWith(".doc")||n.endsWith(".docx")||n.endsWith(".ppt")||n.endsWith(".pptx")||n.endsWith(".txt")||n.endsWith(".rtf")||n.endsWith(".java")||n.endsWith(".cpp");
            if(photos?!image:!document)throw new IllegalArgumentException(f.getName()+ (photos?" is not an image file.":" has an unsupported format."));
            result.add(f);
        }
        return result;
    }

    // A date spinner prevents users from having to type dates manually.
    public static JSpinner datePicker() {
        SpinnerDateModel model = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        return spinner;
    }

    // Date and time controls are combined for assignment deadlines.
    public static JPanel dateTimePicker() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JSpinner date = datePicker();
        JSpinner time = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.MINUTE));
        time.setEditor(new JSpinner.DateEditor(time, "HH:mm"));
        panel.add(date); panel.add(new JLabel("at")); panel.add(time);
        panel.putClientProperty("dateSpinner", date);
        panel.putClientProperty("timeSpinner", time);
        return panel;
    }

    public static String dateTimeValue(JPanel panel) {
        JSpinner date = (JSpinner) panel.getClientProperty("dateSpinner");
        JSpinner time = (JSpinner) panel.getClientProperty("timeSpinner");
        java.util.Calendar d = Calendar.getInstance(); d.setTime((Date) date.getValue());
        java.util.Calendar t = Calendar.getInstance(); t.setTime((Date) time.getValue());
        d.set(Calendar.HOUR_OF_DAY, t.get(Calendar.HOUR_OF_DAY));
        d.set(Calendar.MINUTE, t.get(Calendar.MINUTE));
        d.set(Calendar.SECOND, 0); d.set(Calendar.MILLISECOND, 0);
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(d.getTime());
    }

    // Simple rich-text editor with the three formatting controls requested.
    public static JPanel richTextEditor(JTextPane editor) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        JToolBar tools = new JToolBar(); tools.setFloatable(false);
        JButton bold = button("B"), italic = button("I"), underline = button("U");
        bold.addActionListener(e -> applyStyle(editor, javax.swing.text.StyleConstants.Bold));
        italic.addActionListener(e -> applyStyle(editor, javax.swing.text.StyleConstants.Italic));
        underline.addActionListener(e -> applyStyle(editor, javax.swing.text.StyleConstants.Underline));
        tools.add(bold); tools.add(italic); tools.add(underline);
        panel.add(tools, BorderLayout.NORTH); panel.add(new JScrollPane(editor), BorderLayout.CENTER);
        return panel;
    }

    private static void applyStyle(JTextPane editor, Object attribute) {
        //javax.swing.text.StyledDocument doc = editor.getStyledDocument();
        javax.swing.text.SimpleAttributeSet style = new javax.swing.text.SimpleAttributeSet();
        boolean enabled;
        if (attribute == javax.swing.text.StyleConstants.Bold) enabled = !javax.swing.text.StyleConstants.isBold(editor.getCharacterAttributes());
        else if (attribute == javax.swing.text.StyleConstants.Italic) enabled = !javax.swing.text.StyleConstants.isItalic(editor.getCharacterAttributes());
        else enabled = !javax.swing.text.StyleConstants.isUnderline(editor.getCharacterAttributes());
        if (attribute == javax.swing.text.StyleConstants.Bold) javax.swing.text.StyleConstants.setBold(style, enabled);
        else if (attribute == javax.swing.text.StyleConstants.Italic) javax.swing.text.StyleConstants.setItalic(style, enabled);
        else javax.swing.text.StyleConstants.setUnderline(style, enabled);
        editor.setCharacterAttributes(style, false);
    }


    // Opens a separate rich-text document window and saves the result as an RTF attachment.
    public static File createDocument(Component parent, String windowTitle) {
        JTextPane editor = new JTextPane();
        editor.setFont(new Font("Arial", Font.PLAIN, 14));
        JPanel editorPanel = new JPanel(new BorderLayout(5, 5));
        JToolBar bar = new JToolBar(); bar.setFloatable(false);
        JButton bold = button("Bold"), italic = button("Italic"), underline = button("Underline");
        JComboBox<String> fonts = new JComboBox<>(new String[]{"Arial", "Times New Roman", "Calibri", "Georgia", "Courier New", "Verdana"});
        fonts.addActionListener(e -> { String f=(String)fonts.getSelectedItem(); if(f!=null) applyFont(editor,f); });
        bold.addActionListener(e -> toggle(editor, StyleConstants.Bold));
        italic.addActionListener(e -> toggle(editor, StyleConstants.Italic));
        underline.addActionListener(e -> toggle(editor, StyleConstants.Underline));
        bar.add(bold); bar.add(italic); bar.add(underline); bar.addSeparator(); bar.add(new JLabel("Font: ")); bar.add(fonts);
        editorPanel.add(bar, BorderLayout.NORTH); editorPanel.add(new JScrollPane(editor), BorderLayout.CENTER);
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), windowTitle, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(8,8)); dialog.add(editorPanel,BorderLayout.CENTER);
        final File[] saved = new File[1];
        JButton save=button("Save and attach"), cancel=button("Cancel");
        save.addActionListener(e -> { try { JFileChooser chooser=new JFileChooser(); chooser.setSelectedFile(new File("MyDocument.rtf")); if(chooser.showSaveDialog(dialog)==JFileChooser.APPROVE_OPTION){ File f=chooser.getSelectedFile(); if(!f.getName().toLowerCase().endsWith(".rtf"))f=new File(f.getParentFile(),f.getName()+".rtf"); try(OutputStream out=new FileOutputStream(f)){new RTFEditorKit().write(out,editor.getStyledDocument(),0,editor.getDocument().getLength());} saved[0]=f; dialog.dispose(); } } catch(Exception ex){ error(dialog,ex); }});
        cancel.addActionListener(e -> dialog.dispose()); JPanel actions=new JPanel();actions.add(save);actions.add(cancel);dialog.add(actions,BorderLayout.SOUTH);
        dialog.setSize(760,560);dialog.setLocationRelativeTo(parent);dialog.setVisible(true);return saved[0];
    }
    private static void toggle(JTextPane editor,Object key){
        MutableAttributeSet a=new SimpleAttributeSet(); boolean on;
        if(key==StyleConstants.Bold)on=!StyleConstants.isBold(editor.getCharacterAttributes());
        else if(key==StyleConstants.Italic)on=!StyleConstants.isItalic(editor.getCharacterAttributes());
        else on=!StyleConstants.isUnderline(editor.getCharacterAttributes());
        if(key==StyleConstants.Bold)StyleConstants.setBold(a,on);else if(key==StyleConstants.Italic)StyleConstants.setItalic(a,on);else StyleConstants.setUnderline(a,on);
        editor.setCharacterAttributes(a,false);
    }
    private static void applyFont(JTextPane editor,String name){MutableAttributeSet a=new SimpleAttributeSet();StyleConstants.setFontFamily(a,name);editor.setCharacterAttributes(a,false);}

    public static void openAttachment(Component parent, File file) {
        try { if(file!=null && file.exists() && Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
            else message(parent,"The original attachment is not available on this device.");
        } catch(Exception ex){error(parent,ex);}
    }

    public static String filesText(List<File> files){if(files.isEmpty())return "No files selected";StringBuilder b=new StringBuilder();for(File f:files)b.append(f.getName()).append(" ( ").append(f.length()/1024).append(" KB )\n");return b.toString();}
}
