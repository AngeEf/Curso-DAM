package T1PEV1;

import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;

public class EscribirApellido { // Sustituir por Escribir + tu apellido

  public static Writer escribir = null;

  // Elegimos un número impar entre 11 y 199 (distinto de 55)
  public static int n = 11;

  public static void setFlujo() {
    try {
      // Se abre el flujo de escritura hacia el archivo Excel
      escribir = new FileWriter("Nombre.xls"); // Sustituir Nombre por tu nombre
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static void enviar() {
    try {
      boolean enColumnaA = true; // Empezamos en la columna A (fila 1)

      // Números impares desde n hasta n + 200, ambos inclusive
      for (int i = n; i <= n + 200; i += 2) {
        if (enColumnaA) {
          // Se escribe en la columna A y se salta de línea
          escribir.write(i + "\n");
        } else {
          // El tabulador (\t) mueve el dato a la columna B
          escribir.write("\t" + i + "\n");
        }
        enColumnaA = !enColumnaA; // Alternamos de columna en cada iteración
      }

      System.out.println("Datos escritos correctamente en Nombre.xls.");
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static void cerrarFlujo() {
    try {
      if (escribir != null) {
        escribir.close();
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static void main(String[] args) {
    setFlujo();
    enviar();
    cerrarFlujo();
  }
}
