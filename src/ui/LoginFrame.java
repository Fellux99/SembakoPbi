package ui;

import dao.UserDAO;
import model.User;
import util.SessionManager;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("Login - ERP Sembako PBI Palopo");
        setSize(450, 340);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout());

        JPanel header = new JPanel(new GridBagLayout());
header.setBackground(new Color(27, 94, 32));
header.setPreferredSize(new Dimension(0, 120));

GridBagConstraints gh = new GridBagConstraints();
gh.gridx = 0;
gh.fill = GridBagConstraints.HORIZONTAL;
gh.weightx = 1.0;
gh.insets = new Insets(2, 10, 2, 10);

JLabel l1 = new JLabel("🏪WARUNG GROSIR SEMBAKO", SwingConstants.CENTER);
l1.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
l1.setForeground(Color.WHITE);

JLabel l2 = new JLabel("PBI PALOPO", SwingConstants.CENTER);
l2.setFont(new Font("Arial", Font.BOLD, 18));
l2.setForeground(new Color(200, 255, 200));

// Garis pemisah
JSeparator sep = new JSeparator();
sep.setForeground(new Color(165, 214, 167));

JLabel l3 = new JLabel("Sistem ERP Manajemen Toko", SwingConstants.CENTER);
l3.setFont(new Font("Arial", Font.ITALIC, 12));
l3.setForeground(new Color(165, 214, 167));

gh.gridy = 0; header.add(l1, gh);
gh.gridy = 1; header.add(l2, gh);
gh.gridy = 2; gh.insets = new Insets(2, 30, 2, 30);
header.add(sep, gh);
gh.gridy = 3; gh.insets = new Insets(2, 10, 5, 10);
header.add(l3, gh);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20,50,10,50));
        GridBagConstraints g = new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.insets=new Insets(7,5,7,5);

        txtUsername = new JTextField(); txtUsername.setPreferredSize(new Dimension(0,32));
        txtPassword = new JPasswordField(); txtPassword.setPreferredSize(new Dimension(0,32));

        g.gridx=0;g.gridy=0;g.weightx=0.3; form.add(new JLabel("Username:"),g);
        g.gridx=1;g.weightx=0.7; form.add(txtUsername,g);
        g.gridx=0;g.gridy=1;g.weightx=0.3; form.add(new JLabel("Password:"),g);
        g.gridx=1;g.weightx=0.7; form.add(txtPassword,g);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBackground(new Color(27,94,32));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial",Font.BOLD,14));
        btnLogin.setPreferredSize(new Dimension(0,38));
        g.gridx=0;g.gridy=2;g.gridwidth=2;g.insets=new Insets(15,5,5,5);
        form.add(btnLogin,g);

        // Info login dinamis dari database
StringBuilder infoText = new StringBuilder("<html><center><font color='gray' size='2'>");
try {
    List<model.User> users = userDAO.getAll();
    // Kelompokkan per role
    StringBuilder pemilikStr = new StringBuilder();
    StringBuilder kasirStr   = new StringBuilder();
    StringBuilder gudangStr  = new StringBuilder();
    for (model.User u : users) {
        String entry = u.getUsername() + "/" + u.getPassword();
        switch (u.getRole()) {
            case "pemilik": if(pemilikStr.length()>0) pemilikStr.append(" | "); pemilikStr.append(entry); break;
            case "kasir":   if(kasirStr.length()>0)   kasirStr.append(" | ");   kasirStr.append(entry); break;
            case "gudang":  if(gudangStr.length()>0)  gudangStr.append(" | ");  gudangStr.append(entry); break;
        }
    }
    if (pemilikStr.length() > 0) infoText.append("Pemilik: ").append(pemilikStr).append("<br>");
    if (kasirStr.length()   > 0) infoText.append("Kasir: ").append(kasirStr).append("<br>");
    if (gudangStr.length()  > 0) infoText.append("Gudang: ").append(gudangStr);
} catch (Exception ex) {
    infoText.append("Hubungkan ke database untuk melihat akun");
}
infoText.append("</font></center></html>");
JLabel info = new JLabel(infoText.toString(), SwingConstants.CENTER);

        main.add(header,BorderLayout.NORTH);
        main.add(form,BorderLayout.CENTER);
        main.add(info,BorderLayout.SOUTH);
        add(main);

        btnLogin.addActionListener(e -> login());
        txtPassword.addActionListener(e -> login());
        setVisible(true);
    }

    private void login() {
        String u = txtUsername.getText().trim();
        String p = new String(txtPassword.getPassword());
        if (u.isEmpty()||p.isEmpty()) {
            JOptionPane.showMessageDialog(this,"Username dan password harus diisi!"); return;
        }
        User user = userDAO.login(u,p);
        if (user != null) {
            SessionManager.setCurrentUser(user);
            JOptionPane.showMessageDialog(this,"Selamat datang, "+user.getNamaLengkap()+"!\nRole: "+user.getRole().toUpperCase());
            dispose(); new MainFrame();
        } else {
            JOptionPane.showMessageDialog(this,"Username/password salah atau akun nonaktif!","Gagal",JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
        }
    }
}