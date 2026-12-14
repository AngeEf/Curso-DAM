package T3Entrega1;

import javax.swing.*;
import java.awt.*;

public class Principal {
    // Поля объявлены как public static, чтобы к ним можно было обращаться напрямую
    // из других классов (слушателей событий) без передачи ссылок через конструктор
    public static JFrame marco = new JFrame("DIF T3 Entrega - Angelina Efremova");
    public static JPanel jpSuperior = new JPanel();
    public static JPanel jpInferior = new JPanel();

    // Массивы с данными (индексы от 0 до 3 совпадают для должностей, людей и JLabel)
    public static String[] cargos = {"Director(a)", "Subdirector(a)", "Delegado(a)", "Representante"};
    public static String[] personas = {"Angelina Efremova", "Carlos Gomez", "Lucia Martinez", "David Lopez"};

    // Массив меток привязан к длине массива cargos, чтобы избежать ArrayIndexOutOfBoundsException
    public static JLabel[] jls = new JLabel[cargos.length];
    public static JButton jbMostrar = new JButton("Mostrar");
    public static JScrollBar barra = new JScrollBar();

    // Экземпляры классов-слушателей для обработки событий
    public static EscuchadorBoton escBoton = new EscuchadorBoton();
    public static EscuchadorBarra escBarra = new EscuchadorBarra();

    // 1. Настройка главного окна (JFrame)
    public static void setMarco() {
        marco.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Завершать программу при закрытии окна
        marco.setSize(950, 320);                              // Ширина и высота окна в пикселях
        marco.setLocationRelativeTo(null);                    // Центрировать окно на экране
        // Сетка: 2 строки, 1 столбец, горизонтальный отступ 0, вертикальный отступ 10
        marco.setLayout(new GridLayout(2, 1, 0, 10));
    }

    // 2. Настройка верхней панели (метки и кнопка)
    public static void setJpSuperior() {
        // FlowLayout располагает элементы в ряд с переносом; (выравнивание, отступ X, отступ Y)
        jpSuperior.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 15));
        jpSuperior.setBackground(new Color(30, 30, 60)); // Цвет фона в формате RGB

        // В цикле создаем, настраиваем и добавляем все JLabel
        for (int i = 0; i < jls.length; i++) {
            // Создаем метку с текстом по центру
            jls[i] = new JLabel(cargos[i], SwingConstants.CENTER);
            // ВАЖНО: по умолчанию JLabel прозрачный; без setOpaque(true) цвет фона не отобразится
            jls[i].setOpaque(true);
            // Внутри LayoutManager используем setPreferredSize (обычный setSize игнорируется)
            jls[i].setPreferredSize(new Dimension(215, 45));

            // Задаем начальную подсветку для первого элемента (индекс 0), остальные — темные
            if (i == 0) {
                jls[i].setBackground(Color.YELLOW); // Цвет фона
                jls[i].setForeground(Color.BLACK);  // Цвет текста
            } else {
                jls[i].setBackground(Color.DARK_GRAY);
                jls[i].setForeground(Color.WHITE);
            }

            jpSuperior.add(jls[i]); // Добавляем метку на панель
        }

        // Настраиваем кнопку и привязываем к ней слушатель нажатий
        jbMostrar.setPreferredSize(new Dimension(100, 45));
        jbMostrar.addActionListener(escBoton);
        jpSuperior.add(jbMostrar);
    }

    // 3. Настройка нижней панели (полоса прокрутки)
    public static void setJpInferior() {
        jpInferior.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 35));
        jpInferior.setBackground(new Color(200, 220, 240));

        // Ориентация: 0 (JScrollBar.HORIZONTAL) — горизонтальная, 1 (VERTICAL) — вертикальная
        barra.setOrientation(0);
        // setValues(начальное_значение, размер_ползунка, минимум, максимум)
        // ВАЖНО: реальное максимальное значение = (максимум - размер_ползунка) = 4 - 1 = 3.
        // Итоговые позиции ползунка: 0, 1, 2, 3 (ровно под 4 элемента массива)
        barra.setValues(0, 1, 0, 4);
        barra.setPreferredSize(new Dimension(300, 30));
        // Привязываем слушатель изменения положения ползунка
        barra.addAdjustmentListener(escBarra);

        jpInferior.add(barra);
    }

    // 4. Сборка и отображение окна
    public static void mostrarMarco() {
        marco.add(jpSuperior);
        marco.add(jpInferior);
        // setVisible(true) всегда вызывается в самом конце, после добавления всех компонентов
        marco.setVisible(true);
    }

    public static void main(String[] args) {
        setMarco();
        setJpSuperior();
        setJpInferior();
        mostrarMarco();
    }
}