# Ключевые моменты из материалов курса, которые здесь применены
Использование нескольких Layout в одном JFrame: По примеру VariosLayout из материалов, 
    окно JFrame использует GridLayout(2, 1) как каркас, а внутри него находятся две независимые панели JPanel со своими FlowLayout
Размеры элементов в FlowLayout: Как показано в примере EjFlowLayout, 
    для компонентов внутри FlowLayout используется setPreferredSize(new Dimension(...)), 
    чтобы менеджер компоновки корректно выстраивал их в ряд и не сжимал до минимального размера.
Настройка JScrollBar: Метод barra.setValues(0, 0, 0, 3) задаёт начальное значение 0, ширину ползунка 0 (чтобы максимум не сдвигался), 
    минимум 0 и максимум 3 — аналогично тому, как это делается в DIF T3 9.pdf
Непрозрачность JLabel: Вызов setOpaque(true) позволяет отображать цвет фона на метках JLabel


package efremova1;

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

// Класс реализует ActionListener, чтобы вся логика находилась в одном файле Angelina.java
public class Angelina implements ActionListener {

    // Главное окно
    private static JFrame marco = new JFrame("Marco");

    // Основная панель с GridLayout (2 строки, 1 столбец) для объединения двух FlowLayout (как в VariosLayout)
    private static JPanel jpContenedor = new JPanel();

    // Две панели: jpBotones (верхняя) и jpEtiquetas (нижняя)
    private static JPanel jpBotones = new JPanel();
    private static JPanel jpEtiquetas = new JPanel();

    // Массивы из 3 кнопок и 3 меток
    private static JButton[] jbs = new JButton[6];
    private static JLabel[] jls = new JLabel[6];

    // Начальные надписи для кнопок и меток
    private static String[] textos = {"Nom", "Ap1", "Ap2"};

    // Ваши данные (если есть вторая фамилия, замените третье значение)
    private static String nombre = "Angelina";
    private static String apellido1 = "Efremova";
    private static String apellido2 = "Efremova"; // По условию: если нет 2-й фамилии, выводится 1-я

    // Экземпляр слушателя
    private static Angelina esc = new Angelina();

    // 1. Настройка главного окна
    public static void setMarco() {
        marco.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Завершать программу при закрытии окна
        marco.setSize(500, 230);
        marco.setLocationRelativeTo(null); // Центрировать окно на экране
    }

    // 2. Настройка верхней панели с кнопками (первый FlowLayout)
    public static void setJpBotones() {
        jpBotones.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 25));
        jpBotones.setBackground(new Color(80, 0, 0)); // Тёмно-бордовый фон, как на образце

        for (byte i = 0; i < 3; i++) {
            jbs[i] = new JButton(textos[i]);
            jbs[i].setPreferredSize(new Dimension(90, 40)); // Размер кнопок для FlowLayout
            jbs[i].setActionCommand(textos[i]); // Задаём команду ("Nom", "Ap1", "Ap2")
            jbs[i].addActionListener(esc);      // Подключаем слушатель
            jpBotones.add(jbs[i]);
        }
    }

    // 3. Настройка нижней панели с метками (второй FlowLayout)
    public static void setJpEtiquetas() {
        jpEtiquetas.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 35));
        jpEtiquetas.setBackground(new Color(0, 70, 0)); // Тёмно-зелёный фон, как на образце

        for (byte i = 0; i < 3; i++) {
            jls[i] = new JLabel(textos[i]);
            jls[i].setForeground(Color.WHITE); // Белый цвет текста для контраста
            jpEtiquetas.add(jls[i]);
        }
    }

    // 4. Объединение двух панелей в контейнер с GridLayout (по примеру VariosLayout)
    public static void setJpContenedor() {
        jpContenedor.setLayout(new GridLayout(2, 1, 0, 5)); // 2 строки, 1 столбец, отступ 5px по вертикали
        jpContenedor.setBackground(Color.WHITE); // Цвет разделительной полосы между панелями
        jpContenedor.add(jpBotones);
        jpContenedor.add(jpEtiquetas);
    }

    // 5. Добавление контейнера в окно и отображение
    public static void mostrarMarco() {
        marco.add(jpContenedor);
        marco.setVisible(true);
    }

    // Обработка нажатий на кнопки
    @Override
    public void actionPerformed(ActionEvent e) {
        String comando = e.getActionCommand();

        if (comando.equals("Nom")) {
            jls.setText(nombre);
        } else if (comando.equals("Ap1")) {
            jls[7].setText(apellido1);
        } else if (comando.equals("Ap2")) {
            jls[8].setText(apellido2);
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

if (comando.equals("Nom")) {
jls[0].setText(nombre);
} else if (comando.equals("Ap1")) {
jls[1].setText(apellido1);
} else if (comando.equals("Ap2")) {
jls[2].setText(apellido2);
}
for (byte i = 0; i < 3; i++) {
jls[i] = new JLabel(textos[i]);