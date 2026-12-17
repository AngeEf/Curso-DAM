package T1PEV1;

import java.util.Scanner;

// Clase auxiliar Cerradura para la sincronización entre hilos según el material de clase
class Cerradura {
  public boolean adelante = false; // Indica si Hilo C ha finalizado
}

public class HilosEfremova { // Sustituir por HilosApellido

  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    Cerradura cerr = new Cerradura(); // Recurso compartido para wait / notifyAll

    // --- HILO A ---
    Thread hiloA = new Thread(() -> {
      System.out.println("[Hilo A] Iniciado. Esperando a que finalice Hilo C...");
      synchronized (cerr) {
        while (!cerr.adelante) { // Bucle para evitar falsas notificaciones
          try {
            cerr.wait();
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
          }
        }
      }
      // Espera adicional de 3 segundos tras finalizar Hilo C
      try {
        Thread.sleep(3000);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      System.out.println("[Hilo A] Han pasado 3 segundos adicionales. Hilo A ha finalizado.");
    }, "Hilo A");

    // --- HILO B ---
    Thread hiloB = new Thread(() -> {
      System.out.println("[Hilo B] Iniciado. Esperando a que finalice Hilo C...");
      synchronized (cerr) {
        while (!cerr.adelante) { // Bucle para evitar falsas notificaciones
          try {
            cerr.wait();
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
          }
        }
      }
      // Espera adicional de 3 segundos tras finalizar Hilo C
      try {
        Thread.sleep(3000);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      System.out.println("[Hilo B] Han pasado 3 segundos adicionales. Hilo B ha finalizado.");
    }, "Hilo B");

    // --- HILO C ---
    Thread hiloC = new Thread(() -> {
      System.out.println("[Hilo C] Ejecutándose...");
      try {
        Thread.sleep(1000); // Simulación de tarea de Hilo C
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      System.out.println("[Hilo C] Ha finalizado. Notificando a Hilo A e Hilo B...");

      synchronized (cerr) {
        cerr.adelante = true;
        cerr.notifyAll(); // Despierta simultáneamente a Hilo A e Hilo B
      }
    }, "Hilo C");

    // Primer bucle: gestión de Hilo A e Hilo B
    while (!(hiloA.isAlive() && hiloB.isAlive())) {
      System.out.println("\n--- Menú Principal ---");
      System.out.println("1. Lanzar ejecución de Hilo A.");
      System.out.println("2. Lanzar ejecución de Hilo B.");
      System.out.println("3. Preguntar si Hilo A se está ejecutando.");
      System.out.println("4. Preguntar si Hilo B se está ejecutando.");
      System.out.print("Elige una opción: ");

      String opcion = scanner.nextLine().trim();

      switch (opcion) {
        case "1":
          if (hiloA.getState() == Thread.State.NEW) {
            hiloA.start();
          } else {
            System.out.println("Hilo A ya ha sido lanzado.");
          }
          break;
        case "2":
          if (hiloB.getState() == Thread.State.NEW) {
            hiloB.start();
          } else {
            System.out.println("Hilo B ya ha sido lanzado.");
          }
          break;
        case "3":
          System.out.println("¿Hilo A se está ejecutando? " + (hiloA.isAlive() ? "Sí" : "No"));
          break;
        case "4":
          System.out.println("¿Hilo B se está ejecutando? " + (hiloB.isAlive() ? "Sí" : "No"));
          break;
        default:
          System.out.println("Opción no válida. Introduce 1, 2, 3 o 4.");
      }
    }

    System.out.println("\nAmbos hilos (Hilo A y Hilo B) se están ejecutando.");

    // Segundo bucle: disponible cuando Hilo A e Hilo B están en ejecución
    while (true) {
      System.out.println("\n--- Menú Hilo C ---");
      System.out.println("a. Lanzar ejecución de Hilo C.");
      System.out.print("Elige una opción: ");

      String opcion = scanner.nextLine().trim().toLowerCase();

      if (opcion.equals("a")) {
        if (hiloC.getState() == Thread.State.NEW) {
          hiloC.start();
          break; // Salimos del bucle tras lanzar Hilo C
        } else {
          System.out.println("Hilo C ya ha sido lanzado.");
        }
      } else {
        System.out.println("Opción no válida. Introduce 'a'.");
      }
    }

    // Esperamos a que todos los hilos terminen antes de cerrar el programa
    try {
      hiloC.join();
      hiloA.join();
      hiloB.join();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    scanner.close();
    System.out.println("\nTodos los hilos han finalizado correctamente.");
  }
}
