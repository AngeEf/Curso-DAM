что значит вот эты строка - "%-5s %-15s %-10s\n"
Давайте разберем её на части. Каждое выражение начинается со знака процента %:
<> %-5s — это место для первого слова (например, "ID").
<> %-15s — место для второго слова (например, "Marca").
<> %-10s — место для третьего слова (например, "Longitud").
<> \n — это невидимый символ "переход на новую строку" (Enter).

А теперь разберем, что значит каждый символ внутри самого выражения, например %-15s:
<> % — говорит Java: "здесь будет вставлена какая-то переменная".
<> - (минус) — означает выравнивание по левому краю. Если убрать минус, текст прижмется к правому краю колонки.
<> 15 — означает, что под это слово выделяется ровно 15 символов (ширина колонки). Если слово короче (например, "Nike" — 4 буквы),
Java автоматически добавит 11 пробелов после него.
<> s (от слова String) — означает, что вставляемые данные нужно воспринимать как текст (строку).

-----------------------------------
1
## Универсальное чтение таблицы через ResultSetMetaData - leerUniversal
В методичке этот способ используется в базовом методе Leer(), чтобы вывести любую таблицу без ручного перечисления названий столбцов.
### Как это работает: 
getColumnCount() узнаёт число столбцов в выборке, 
getColumnName(n) возвращает имя каждого столбца, 
rs.getObject(n) считывает значение ячейки независимо от её типа данных.
2
## Проверка значений NULL через wasNull() - leerConControlDeNulos
При чтении числовых полей (getInt, getDouble) JDBC возвращает 0 или 0.0, даже если в таблице записан NULL. 
Метод wasNull() проверяет, было ли последнее прочитанное поле пустым в базе данных.
Важно: вызывать rs.wasNull() нужно сразу после rs.get...() для конкретного столбца, до чтения следующего поля.
3
## Обработка взаимоблокировок (SQLTransactionRollbackException) - actualizarConReintentos
Если два процесса одновременно пытаются изменить одну и ту же строку, возникает взаимоблокировка (interbloqueo). 
В курсе она решается циклом повторных попыток с паузой Thread.sleep()
4
## Копирование столбцов из БД в одномерные массивы Java - leerEnArrays
В задачах на повторение требуется считать данные в массивы фиксированной длины, вывести их, обновить таблицу в БД, 
снова перезаписать массивы и вывести повторно
### Как это работает: 
счётчик i синхронно заполняет ячейки всех трёх массивов при каждом проходе rs.next(), 
а проверка i < 5 защищает от выхода за границы массива ArrayIndexOutOfBoundsException
5
## Параметризация UPDATE и DELETE (PreparedStatement и аргументы) - restarLongitudConParametro & borrarPorId
Вместо жёстко вшитых чисел в строке SQL в примерах курса используются знаки ? в PreparedStatement и передача ID через аргумент метода.
6
## Частичная выборка и составные условия (AND / OR) - consultaCondicionCompuesta
в ResultSet можно обращаться только к тем столбцам, которые перечислены после SELECT (если не указан id, вызов rs.getInt("id") выбросит SQLException).
7
## Интерактивный ввод с клавиатуры (Scanner) - actualizarAlturaDesdeTeclado
В задачах, где значение для обновления вводит пользователь, Scanner объединяют с PreparedStatement.
не вызывайте sc.close(), если планируете читать с клавиатуры в других методах программы, так как это закроет стандартный поток System.in
8
## SQL-подготовка в MySQL Workbench и оформление пакета
Перед запуском Java-программы база данных и таблица создаются в MySQL Workbench (учитывая порт 3307 и часовой пояс)
-- Устранение ошибки часового пояса на уровне сервера MySQL
SET GLOBAL time_zone = '+02:00';

-- Создание базы данных и таблицы для Entrega 1
CREATE DATABASE IF NOT EXISTS productos;
USE productos;

CREATE TABLE calzado (
id INT AUTO_INCREMENT PRIMARY KEY,
marca VARCHAR(50) NOT NULL,
longitud DOUBLE NOT NULL
);


Перевод и требования задания («AD T2 PE.pdf»)
Имя проекта: NombreApellido_T2 (где Nombre — ваше имя, а Apellido — первая фамилия)
.
Структура пакетов: внутри проекта создается пакет nombre, а в нём класс Apellido.java (например, для Marta Ruiz: пакет marta, класс Ruiz.java)
.
Параметры подключения к MySQL: пользователь root, пароль 1234, порт 3307
.
Сдача: проект отправляется целиком в сжатом виде (ZIP/RAR), время выполнения — 60 минут
.
Суть задания:
Использовать скрипт autoresb.sql (база данных autores2, таблица autores)
.
Из Java отправить две дополнительные строки с авторами
.
Из Java прибавить 1 к веку (Siglo) для всех авторов, живших ранее XVIII века (Siglo < 18)
.
Из Java вывести полное содержимое базы данных в консоль
.
1. Подготовка базы данных в MySQL Workbench
   Перед запуском Java-программы создайте схему autores2 и таблицу autores, после чего примените исходные данные из autoresb.sql
   :
   -- Creación de la base de datos y tabla
   CREATE DATABASE IF NOT EXISTS autores2;
   USE autores2;

DROP TABLE IF EXISTS autores;
CREATE TABLE autores (
IdAutor INT PRIMARY KEY,
Nombre VARCHAR(100) NOT NULL,
Siglo INT NOT NULL
);

-- Datos iniciales de autoresb.sql
INSERT INTO autores (IdAutor, Nombre, Siglo) VALUES ('1', 'Cervantes', 17);
INSERT INTO autores (IdAutor, Nombre, Siglo) VALUES ('2', 'Lapierre', 20);
INSERT INTO autores (IdAutor, Nombre, Siglo) VALUES ('3', 'Buero Vallejo', 20);
INSERT INTO autores (IdAutor, Nombre, Siglo) VALUES ('4', 'Kate Mosse', 21);
INSERT INTO autores (IdAutor, Nombre, Siglo) VALUES ('5', 'Lope de Vega', 17);
INSERT INTO autores (IdAutor, Nombre, Siglo) VALUES ('6', 'Mary Shelley', 18);
2. Исходный код Java (Apellido.java)
   Важно: Замените имя пакета nombre и имя класса Apellido на ваши реальные имя и фамилию (например, package marta; и public class Ruiz)
   .
   package nombre; // Sustituir por tu nombre: package <tunombre>;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Apellido { // Sustituir por tu apellido: public class <Tuapellido>

    // Parámetros de conexión indicados en el enunciado
    private static final String URL = "jdbc:mysql://localhost:3307/autores2?serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "1234";

    private Connection conexion = null;

    /**
     * Establece la conexión con la base de datos 'autores2' en el puerto 3307.
     */
    public void conectar() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            if (conexion != null) {
                System.out.println("-> Conexión establecida con éxito con la base de datos 'autores2'.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("Error: Driver MySQL no encontrado en el classpath.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos.");
            e.printStackTrace();
        }
    }

    /**
     * Inserta dos filas de datos adicionales desde Java.
     * Dado que el script original llega hasta el IdAutor 6, usamos 7 y 8.
     */
    public void insertarDosAutores() {
        String sql = "INSERT INTO autores (IdAutor, Nombre, Siglo) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            // Fila 1 adicional (ejemplo: Quevedo, Siglo 17)
            ps.setInt(1, 7);
            ps.setString(2, "Francisco de Quevedo");
            ps.setInt(3, 17);
            ps.executeUpdate();

            // Fila 2 adicional (ejemplo: Federico García Lorca, Siglo 20)
            ps.setInt(1, 8);
            ps.setString(2, "Federico Garcia Lorca");
            ps.setInt(3, 20);
            ps.executeUpdate();

            System.out.println("-> Se han insertado 2 autores adicionales correctamente.");
        } catch (SQLException e) {
            System.err.println("Error al insertar los autores adicionales.");
            e.printStackTrace();
        }
    }

    /**
     * Suma 1 al siglo de todos los autores anteriores al siglo 18 (Siglo < 18).
     */
    public void actualizarSigloAnterioresA18() {
        String sql = "UPDATE autores SET Siglo = Siglo + 1 WHERE Siglo < 18";
        try (Statement st = conexion.createStatement()) {
            int filasModificadas = st.executeUpdate(sql);
            System.out.println("-> Se ha sumado 1 al siglo de " + filasModificadas + " autor(es) anteriores al siglo 18.");
        } catch (SQLException e) {
            System.err.println("Error al actualizar los siglos de los autores.");
            e.printStackTrace();
        }
    }

    /**
     * Muestra el contenido completo de la base de datos por consola.
     */
    public void mostrarContenidoCompleto() {
        String sql = "SELECT IdAutor, Nombre, Siglo FROM autores ORDER BY IdAutor ASC";
        System.out.println("\n================ CONTENIDO COMPLETO DE AUTORES ================");
        System.out.printf("%-10s %-30s %-10s\n", "IdAutor", "Nombre", "Siglo");
        System.out.println("---------------------------------------------------------------");

        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("IdAutor");
                String nombre = rs.getString("Nombre");
                int siglo = rs.getInt("Siglo");

                System.out.printf("%-10d %-30s %-10d\n", id, nombre, siglo);
            }
            System.out.println("===============================================================\n");
        } catch (SQLException e) {
            System.err.println("Error al consultar la tabla autores.");
            e.printStackTrace();
        }
    }

    /**
     * Cierra la conexión a la base de datos.
     */
    public void desconectar() {
        if (conexion != null) {
            try {
                conexion.close();
                System.out.println("-> Conexión cerrada.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        Apellido ejercicio = new Apellido();

        // 1. Establecer conexión
        ejercicio.conectar();

        // 2. Insertar dos filas adicionales
        ejercicio.insertarDosAutores();

        // 3. Sumar 1 al siglo de autores anteriores al siglo 18
        ejercicio.actualizarSigloAnterioresA18();

        // 4. Mostrar el contenido completo de la tabla
        ejercicio.mostrarContenidoCompleto();

        // 5. Cerrar recursos
        ejercicio.desconectar();
    }
}
3. Пошаговое пояснение решения
   Подключение к базе данных (conectar)
   Строка подключения настроена под требования билета: jdbc:mysql://localhost:3307/autores2 с пользователем root и паролем 1234
   .
   Параметр serverTimezone=UTC гарантирует отсутствие ошибок несовместимости часовых поясов.
   Вставка двух дополнительных записей (insertarDosAutores)
   В исходном файле autoresb.sql присутствуют авторы с IdAutor от 1 до 6
   .
   Программа через PreparedStatement добавляет две записи с новыми идентификаторами 7 и 8
   .
   Обновление века (actualizarSigloAnterioresA18)
   Выполняется SQL-запрос UPDATE autores SET Siglo = Siglo + 1 WHERE Siglo < 18
   .
   Авторы XVII века (Cervantes, Lope de Vega, а также добавленный Quevedo) получают значение Siglo = 18. Авторы XVIII, XX и XXI веков остаются без изменений
   .
   Вывод всех данных (mostrarContenidoCompleto)
   Запрос SELECT IdAutor, Nombre, Siglo FROM autores ORDER BY IdAutor ASC выбирает все актуальные строки
   .
   С помощью форматированного вывода System.out.printf данные отображаются в виде ровной таблицы в консоли.
   🧩 Если нужно, могу показать, как упаковать этот проект в Eclipse или IntelliJ IDEA, чтобы экспортировать ровно в том виде, который требует преподаватель.
