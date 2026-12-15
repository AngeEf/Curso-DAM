package T3Entrega1;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Для кнопок (JButton) всегда реализуем интерфейс ActionListener
public class EscuchadorBoton implements ActionListener {
    @Override
    public void actionPerformed(ActionEvent e) {
        // Узнаем текущую позицию ползунка (число от 0 до 3)
        int indice = Principal.barra.getValue();
        // Меняем текст у соответствующей метки, склеивая должность и имя из массивов
        Principal.jls[indice].setText(Principal.cargos[indice] + ": " + Principal.personas[indice]);
    }
}
