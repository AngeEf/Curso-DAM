package T3PE;


import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "acontecimientos")
public class Efremova {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "mes_inicio", nullable = false, length = 50)
  private String mesInicio;

  @Column(name = "mes_fin", nullable = false, length = 50)
  private String mesFin;

  public Efremova(String mesInicio, String mesFin) {
    setMesInicio(mesInicio);
    setMesFin(mesFin);
  }

  // ID
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  // MesInicio
  public String getMesInicio() {
    return mesInicio;
  }

  public void setMesInicio(String mesInicio) {
    this.mesInicio = mesInicio;
  }

  // MesFin
  public String getMesFin() {
    return mesFin;
  }

  public void setMesFin(String mesFin) {
    this.mesFin = mesFin;
  }

  public void show() {
    System.out.println(
        "ID: " + getId() + " | Mes de inicio: " + getMesInicio() + " | Mes de finalizacion: " + getMesFin());
  }

  public static void main(String[] args) {
    Configuration configuration = new Configuration();
    configuration.addAnnotatedClass(Efremova.class);

    configuration.setProperty("jakarta.persistence.jdbc.driver", "com.mysql.cj.jdbc.Driver");
    configuration.setProperty("jakarta.persistence.jdbc.url",
        "jdbc:mysql://localhost:3307/eventos?serverTimezone=UTC");
    configuration.setProperty("jakarta.persistence.jdbc.user", "root");
    configuration.setProperty("jakarta.persistence.jdbc.password", "1234");

    configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
    configuration.setProperty("hibernate.show_sql", "true");
    configuration.setProperty("hibernate.format_sql", "true");

    try (SessionFactory sessionFactory = configuration.buildSessionFactory();
         Session session = sessionFactory.openSession()) {
      session.beginTransaction();
      session.persist(new Efremova("Enero", "Febrero"));
      session.persist(new Efremova("Octubre", "Noviembre"));
      session.persist(new Efremova("Marzo", "Abril"));
      session.persist(new Efremova("Mayo", "Junio"));
      session.persist(new Efremova("Julio", "Agosto"));
      session.getTransaction().commit();

      System.out.println("Acontecimientos desde la BD (excepto Octubre)");
      List<Efremova> sinOctubre = session.createQuery("FROM Efremova WHERE mesInicio != :mes", Efremova.class)
          .setParameter("mes", "Octubre").getResultList();

      for (Efremova a : sinOctubre) {
        a.show();
      }

      System.out.println("Borrando el tercer acontecimiento");
      session.beginTransaction();
      Long idBorrar = 3L;
      Efremova acontecimientoBorrar = session.find(Efremova.class, idBorrar);

      if (acontecimientoBorrar != null) {
        session.remove(acontecimientoBorrar);
        session.getTransaction().commit();
        System.out.println("Borrado correctamente");
      } else {
        System.out.println("No borrado, ya que no existe el acontecimiento con ID " + idBorrar);
        session.getTransaction().rollback();
      }

      System.out.println("Contenido final de la tabla 'acontecimientos'");
      List<Efremova> todos = session.createQuery("FROM Efremova", Efremova.class).getResultList();
      for (Efremova a : todos) {
        a.show();
      }

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

}
