
    <dependencies>
        <!-- Jakarta Persistence API 3.1.0 -->
        <dependency>
            <groupId>jakarta.persistence</groupId>
            <artifactId>jakarta.persistence-api</artifactId>
            <version>3.1.0</version>
        </dependency>

        <!-- Hibernate Core 6.4.4.Final -->
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>6.4.4.Final</version>
        </dependency>

        <!-- MySQL Connector 8.3.0 -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>8.3.0</version>
        </dependency>
    </dependencies>

// directory META-INF/persistence.xml

<?xml version="1.0" encoding="UTF-8"?>
<persistence version="3.0"
xmlns="https://jakarta.ee"
xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
xsi:schemaLocation="https://jakarta.ee https://jakarta.ee/persistence_3_0.xsd">
<persistence-unit name="eventos-pu" transaction-type="RESOURCE_LOCAL">
<provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>
<class>nombre.Apellido</class>
<properties>
<property name="jakarta.persistence.jdbc.driver" value="com.mysql.cj.jdbc.Driver"/>
<property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3307/eventos?serverTimezone=UTC"/>
<property name="jakarta.persistence.jdbc.user" value="root"/>
<property name="jakarta.persistence.jdbc.password" value="1234"/>
<property name="hibernate.dialect" value="org.hibernate.dialect.MySQLDialect"/>
<property name="hibernate.show_sql" value="true"/>
</properties>
</persistence-unit>
</persistence>

// java maven class
package nombre; // Замените на ваше имя (например: angelina)

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.List;

@Entity
@Table(name = "acontecimientos")
public class Apellido { // Замените на вашу фамилию (например: Efremova)

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mes_inicio", nullable = false, length = 50)
    private String mesInicio;

    @Column(name = "mes_fin", nullable = false, length = 50)
    private String mesFin;

    /* Пустой конструктор обязателен для JPA/Hibernate */
    public Apellido() {}

    /* Конструктор с параметрами */
    public Apellido(String mesInicio, String mesFin) {
        setMesInicio(mesInicio);
        setMesFin(mesFin);
    }

    /* Геттеры и сеттеры */
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMesInicio() {
        return mesInicio;
    }

    public void setMesInicio(String mesInicio) {
        this.mesInicio = mesInicio;
    }

    public String getMesFin() {
        return mesFin;
    }

    public void setMesFin(String mesFin) {
        this.mesFin = mesFin;
    }

    /* Метод вывода одной записи */
    public void show() {
        System.out.println("ID: " + getId() + " | Mes de inicio: " + getMesInicio() + " | Mes de finalización: " + getMesFin());
    }

    public static void main(String[] args) {
        /* 1. Нативная конфигурация Hibernate */
        Configuration configuration = new Configuration();
        configuration.addAnnotatedClass(Apellido.class); // Замените на ВашКласс.class

        /* Параметры подключения к MySQL */
        configuration.setProperty("jakarta.persistence.jdbc.driver", "com.mysql.cj.jdbc.Driver");
        configuration.setProperty("jakarta.persistence.jdbc.url", "jdbc:mysql://localhost:3307/eventos?serverTimezone=UTC");
        configuration.setProperty("jakarta.persistence.jdbc.user", "root");
        configuration.setProperty("jakarta.persistence.jdbc.password", "1234");

        /* Свойства Hibernate */
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
        configuration.setProperty("hibernate.show_sql", "true");
        configuration.setProperty("hibernate.format_sql", "true");

        try (SessionFactory sessionFactory = configuration.buildSessionFactory();
             Session session = sessionFactory.openSession()) {

            // =========================================================
            // 2. Отправка 5 событий в БД (одно из них начинается в "Octubre")
            // =========================================================
            session.beginTransaction();
            session.persist(new Apellido("Enero", "Febrero"));
            session.persist(new Apellido("Octubre", "Noviembre")); // Начинается в октябре
            session.persist(new Apellido("Marzo", "Abril"));       // 3-е событие (будет удалено)
            session.persist(new Apellido("Mayo", "Junio"));
            session.persist(new Apellido("Julio", "Agosto"));
            session.getTransaction().commit();
            System.out.println("-> Cinco acontecimientos insertados correctamente.\n");

            // =========================================================
            // 3. Вывод из БД всех записей, КРОМЕ начавшихся в "Octubre"
            // =========================================================
            System.out.println("--- Acontecimientos desde la BD (excepto los iniciados en Octubre) ---");
            List<Apellido> sinOctubre = session.createQuery(
                    "FROM Apellido WHERE mesInicio != :mes", Apellido.class)
                    .setParameter("mes", "Octubre")
                    .getResultList();

            for (Apellido a : sinOctubre) {
                a.show();
            }

            // =========================================================
            // 4. Удаление третьего события (ID = 3L)
            // =========================================================
            System.out.println("\n--- Borrando el tercer acontecimiento (ID = 3) ---");
            session.beginTransaction();
            Long idBorrar = 3L;
            Apellido acontecimientoBorrar = session.find(Apellido.class, idBorrar);

            if (acontecimientoBorrar != null) {
                session.remove(acontecimientoBorrar);
                session.getTransaction().commit();
                System.out.println("-> Tercer acontecimiento borrado correctamente.");
            } else {
                System.out.println("-> No borrado, ya que no existe el acontecimiento con ID " + idBorrar);
                session.getTransaction().rollback();
            }

            // =========================================================
            // 5. Вывод ВСЕХ оставшихся записей напрямую из БД
            // =========================================================
            System.out.println("\n--- Contenido final completo de la tabla 'acontecimientos' ---");
            List<Apellido> todos = session.createQuery("FROM Apellido", Apellido.class).getResultList();
            for (Apellido a : todos) {
                a.show();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}