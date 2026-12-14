package T3Entrega1;

import java.awt.*;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;

// Для полосы прокрутки (JScrollBar) всегда реализуем интерфейс AdjustmentListener
public class EscuchadorBarra implements AdjustmentListener {

    @Override
    public void adjustmentValueChanged(AdjustmentEvent e) {
        // Получаем новое значение ползунка из события e (от 0 до 3)
        int seleccionado = e.getValue();

        // Проходим по всем меткам: выбранную подсвечиваем желтым, остальные сбрасываем в серый
        for (int i = 0; i < Principal.jls.length; i++) {
            if (i == seleccionado) {
                Principal.jls[i].setBackground(Color.YELLOW);
                Principal.jls[i].setForeground(Color.BLACK);
            } else {
                Principal.jls[i].setBackground(Color.DARK_GRAY);
                Principal.jls[i].setForeground(Color.WHITE);
            }
        }
    }
}
