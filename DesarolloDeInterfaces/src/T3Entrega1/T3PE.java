package T3Entrega1;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class T3PE  implements ActionListener {
  private static final JFrame marco = new JFrame("Marco");
  private static final JPanel jpContenedor = new JPanel();

  private static final JPanel jpBotones = new JPanel();
  private static final JPanel jpEtiquetas = new JPanel();

  private static final JButton[] jbs = new JButton[6];
  private static final JLabel[] jls = new JLabel[6];

  private static final String[] textos = { "Nom", "Ap1", "Ap2" };
  private static final String nombre = "Angelina";
  private static final String apellido1 = "Efremova1";
  private static final String apellido2 = "Efremova2";

  private static final T3PE esc = new T3PE();

  public static void setMarco() {
    marco.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    marco.setSize(500, 230);
    marco.setLocationRelativeTo(null);
  }

  public static void setJpBotones() {
    jpBotones.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 25));
    jpBotones.setBackground(Color.YELLOW);
    jpBotones.setForeground(Color.BLACK);

    for (byte i = 0; i < 3; i++) {
      jbs[i] = new JButton(textos[i]);
      jbs[i].setPreferredSize(new Dimension(90, 40));
      jbs[i].setActionCommand(textos[i]);
      jbs[i].addActionListener(esc);
      jpBotones.add(jbs[i]);
    }

  }

  public static void setJpEtiquetas() {
    jpEtiquetas.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 35));
    jpEtiquetas.setBackground(Color.DARK_GRAY);

    for (byte i = 0; i < 3; i++) {
      jls[i] = new JLabel(textos[i]);
      jls[i].setForeground(Color.WHITE);
      jpEtiquetas.add(jls[i]);
    }

  }

  public static void setJpContenedor() {
    jpContenedor.setLayout(new GridLayout(2, 1, 0, 5));
    jpContenedor.setBackground(Color.WHITE);
    jpContenedor.add(jpBotones);
    jpContenedor.add(jpEtiquetas);

  }

  public static void mostrarMarco() {
    marco.add(jpContenedor);
    marco.setVisible(true);
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    String comando = e.getActionCommand();

    switch (comando) {
      case "Nom" -> jls[0].setText(nombre); //
      case "Ap1" -> jls[1].setText(apellido1);
      case "Ap2" -> jls[2].setText(apellido2);
    }
  }

  public static void main(String[] args) {
    setMarco();
    setJpBotones();
    setJpEtiquetas();
    setJpContenedor();
    mostrarMarco();
  }
}
