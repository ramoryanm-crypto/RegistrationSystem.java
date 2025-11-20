import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RegistrationForm extends JFrame {

    JTextField txtName, txtMobile, txtDOB;
    JTextArea txtAddress;
    JRadioButton male, female;
    JCheckBox terms;
    JTable table;
    DefaultTableModel model;

    Connection conn;

    public RegistrationForm() {
        setTitle("Registration Form");
        setSize(800, 500);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Load MySQL Driver
        loadDriver();

        // Connect to Database
        connect();

       
        JLabel lblTitle = new JLabel("Registration Form");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBounds(20, 10, 300, 30);
        add(lblTitle);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(20, 60, 100, 25);
        add(lblName);

        txtName = new JTextField();
        txtName.setBounds(120, 60, 150, 25);
        add(txtName);

        JLabel lblMobile = new JLabel("Mobile:");
        lblMobile.setBounds(20, 100, 100, 25);
        add(lblMobile);

        txtMobile = new JTextField();
        txtMobile.setBounds(120, 100, 150, 25);
        add(txtMobile);

        JLabel lblGender = new JLabel("Gender:");
        lblGender.setBounds(20, 140, 100, 25);
        add(lblGender);

        male = new JRadioButton("Male");
        male.setBounds(120, 140, 70, 25);
        female = new JRadioButton("Female");
        female.setBounds(200, 140, 80, 25);

        ButtonGroup bg = new ButtonGroup();
        bg.add(male);
        bg.add(female);

        add(male);
        add(female);

        JLabel lblDOB = new JLabel("DOB:");
        lblDOB.setBounds(20, 180, 150, 25);
        add(lblDOB);

        txtDOB = new JTextField("dd-mm-yyyy");
        txtDOB.setBounds(120, 180, 150, 25);
        add(txtDOB);

        JLabel lblAddress = new JLabel("Address:");
        lblAddress.setBounds(20, 220, 100, 25);
        add(lblAddress);

        txtAddress = new JTextArea();
        txtAddress.setBounds(120, 220, 150, 80);
        add(txtAddress);

        terms = new JCheckBox("Accept Terms and Conditions");
        terms.setBounds(20, 310, 250, 30);
        add(terms);

        JButton btnSubmit = new JButton("Submit");
        btnSubmit.setBounds(20, 350, 100, 30);
        add(btnSubmit);

        JButton btnReset = new JButton("Reset");
        btnReset.setBounds(140, 350, 100, 30);
        add(btnReset);

  
        model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Mobile");
        model.addColumn("Gender");
        model.addColumn("DOB");
        model.addColumn("Address");

        table = new JTable(model);

        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(300, 20, 450, 400);
        add(sp);

 
        loadTable();

        // Button events
        btnSubmit.addActionListener(e -> submit());
        btnReset.addActionListener(e -> reset());
    }

    
    public void loadDriver() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL Driver Loaded!");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, "MySQL Driver not found!");
        }
    }

    
    public void connect() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost/studentdb", "root", "");
            System.out.println("Connected to Database!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage());
        }
    }

   
    public void submit() {
        if (!terms.isSelected()) {
            JOptionPane.showMessageDialog(this, "Please accept Terms first.");
            return;
        }

        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database not connected!");
            return;
        }

        String name = txtName.getText();
        String mobile = txtMobile.getText();
        String gender = male.isSelected() ? "Male" : "Female";
        String dob = txtDOB.getText();
        String address = txtAddress.getText();

        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO registration(name, mobile, gender, dob, address) VALUES(?,?,?,?,?)"
            );

            ps.setString(1, name);
            ps.setString(2, mobile);
            ps.setString(3, gender);
            ps.setString(4, dob);
            ps.setString(5, address);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Record Saved!");
            loadTable();
            reset();
            ps.close();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

   
    public void loadTable() {
        if (conn == null) return;
        model.setRowCount(0);

        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM registration");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("mobile"),
                        rs.getString("gender"),
                        rs.getString("dob"),
                        rs.getString("address")
                });
            }

            st.close();

        } catch (SQLException e) {
            System.out.println("Table Load Error: " + e.getMessage());
        }
    }

 
    public void reset() {
        txtName.setText("");
        txtMobile.setText("");
        txtDOB.setText("");
        txtAddress.setText("");
        male.setSelected(false);
        female.setSelected(false);
        terms.setSelected(false);
    }

    public static void main(String[] args) {
        new RegistrationForm().setVisible(true);
    }
}
