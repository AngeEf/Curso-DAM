package T1PEV1;


import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

public class LeerApellido { // Sustituir por Leer + tu apellido

  public static Reader leer = null;
  public static String codigoRecibido = "";

  public static void setFlujo() {
    try {
      // Se abre el flujo de lectura desde el archivo Excel
      leer = new FileReader("Nombre.xls"); // Sustituir Nombre por tu nombre
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static void recibir() {
    try {
      int caracter;
      // Leemos carácter a carácter hasta el final del archivo (-1)
      while ((caracter = leer.read()) != -1) {
        codigoRecibido += (char) caracter;
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static void cerrarFlujo() {
    try {
      if (leer != null) {
        leer.close();
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static void mostrarColumnaB() {
    System.out.println("Números de la segunda columna (B):");
    // Separamos el contenido leído por líneas
    String[] lineas = codigoRecibido.split("\n");

    for (String linea : lineas) {
      // Si la línea contiene tabulador, tiene dato en la columna B
      if (linea.contains("\t")) {
        String[] columnas = linea.split("\t");
        if (columnas.length > 1 && !columnas[6].isBlank()) {
          System.out.println(columnas[6].trim());
        }
      }
    }
  }

  public static void main(String[] args) {
    setFlujo();
    recibir();
    cerrarFlujo();
    mostrarColumnaB();
  }
}
