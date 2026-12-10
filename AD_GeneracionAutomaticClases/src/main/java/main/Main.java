package main;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import model.*;

public class Main {

	private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

	public static void main(String[] args) {
		LOG_HIBERNATE.setLevel(Level.SEVERE);
		EntityManagerFactory emf = Persistence.createEntityManagerFactory("clasePU");
		EntityManager em = emf.createEntityManager();
		try {
//			listadoNombresPaises(em);
//			verIdiomas(em, "Spain");
//			insertarContinente(em,"Chiquitistan");
//			insertarIdiomaPais(em, "Spain", "Shambala", true);
//			insertarRegion(em,"Chiquitistan","Regios de la pandera");//grabar un nueva region 

			// metodo que inserte nuevas estadisticas para un pais
			// 2026
			// poblacion 490935642
			// PIB 1690000000000
//			insertarEstadisticasPais(em, "España",2026,490935642,1690000000000L);//cuando utilizamos un long tenemos que poner L

//			modificaNombrePais(em,"Spain","Espana");

			// METOD QUE BORRA
			borrarRegistro(em, "region");

		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
		em.close();
		emf.close();
	}
	private static void borrarContinente(EntityManager em, String continente) {
		
	}

		

	//borrar registro de manera MANUAL
	private static void borrarRegistro(EntityManager em, String region) {
		EntityTransaction tx = em.getTransaction();
		String jpql1 = "FROM Regions WHERE name=:region"; // consulta para saber el id del pais
		try {
			tx.begin();
			Regions r = em.createQuery(jpql1, Regions.class).setParameter("region", region).getSingleResult();
			em.remove(r);
			tx.commit();

		} catch (Exception e) {
			tx.rollback(); // SI ALGO FALLA HACEMOS UN rollback para volver atras
			System.out.println("Error " + e.getMessage());
		}

	}

	private static void modificaDatosPais(EntityManager em, String pais, int area, LocalDate fecha) {
		EntityTransaction tx = em.getTransaction();
		String jpql1 = "FROM Countries WHERE name=:pais"; // consulta para saber el id del pais

		try {
			tx.begin();
			Countries c = em.createQuery(jpql1, Countries.class).setParameter("pais", pais).getSingleResult();

			c.setArea(new BigDecimal(area));// creamos para convertir
			c.setNationalDay(java.sql.Date.valueOf(fecha));

			tx.commit();
			System.out.println("Modificacion correcta");
		} catch (Exception e) {
			tx.rollback(); // SI ALGO FALLA HACEMOS UN rollback para volver atras
			System.out.println("Error " + e.getMessage());
		}

	}

	// metodo UPDATE que modifica el nombre de un pais
	private static void modificaNombrePais(EntityManager em, String nombreViejo, String nombreNuevo) {
		EntityTransaction tx = em.getTransaction();
		String jpql1 = "FROM Countries WHERE name=:pais"; // consulta para saber el id del pais

		try {
			tx.begin();
			Countries c = em.createQuery(jpql1, Countries.class).setParameter("pais", nombreViejo).getSingleResult();

			c.setName(nombreNuevo); // modificacion hecha -- YA ESTA

			tx.commit();
			System.out.println("Modificacion correcta");
		} catch (Exception e) {
			tx.rollback(); // SI ALGO FALLA HACEMOS UN rollback para volver atras
			System.out.println("Error " + e.getMessage());
		}

	}

	private static void insertarEstadisticasPais(EntityManager em, String pais, int año, int poblacion, Long pib) {
		EntityTransaction tx = em.getTransaction();
		String jpql1 = "FROM Countries WHERE name=:pais"; // consulta para saber el id del pais
		try {
			tx.begin();
			Countries c = em.createQuery(jpql1, Countries.class).setParameter("pais", pais).getSingleResult();
			CountryStatsId id = new CountryStatsId(c.getCountryId(), año);

			CountryStats e = new CountryStats(id, c, poblacion, pib);

			em.persist(e);

			tx.commit();
		} catch (Exception e) {
			tx.rollback(); // SI ALGO FALLA HACEMOS UN rollback para volver atras
		}

	}

	// metodo para crear una nueva region
	private static void insertarRegion(EntityManager em, String continente, String region) {
		EntityTransaction tx = em.getTransaction();
		String jpql1 = "FROM countinents WHERE name=:continente"; // consulta para saber el id del pais

		try {
			tx.begin();
			Continents c = em.createQuery(jpql1, Continents.class).setParameter("continente", continente)
					.getSingleResult();

			Regions r = new Regions(c, region);

			em.persist(r);

			System.out.println("ID: " + r.getRegionId()); // para comprobar que se guardo
			tx.commit();
			System.out.println("Grabacion correcta");
		} catch (Exception e) {
			tx.rollback(); // SI ALGO FALLA HACEMOS UN rollback para volver atras
			System.out.println("Error " + e.getMessage());
		}

	}

	private static void insertarIdiomaPais(EntityManager em, String nombrePais, String nombreIdioma,
			boolean idiomaOficial) {
		// Buscamos el codigo de pais
		// buscamos el codigo del idioma

		// el boolean es para saber si el idioma es oficial
		EntityTransaction tx = em.getTransaction();
		String jpql1 = "FROM countries WHERE name=:nombrePais"; // consulta para saber el id del pais
		String jpql2 = "FROM languages WHERE name=:nombreIdioma";// consulta para saber el id del idioma
		try {
			tx.begin();// empezamos la transaccion
			Countries c = em.createQuery(jpql1, Countries.class).setParameter("nombrePais", nombrePais)
					.getSingleResult();

			Languages l = em.createQuery(jpql2, Languages.class).setParameter("nombreIdioma", nombreIdioma)
					.getSingleResult();

			CountryLanguagesId id = new CountryLanguagesId(c.getCountryId(), l.getLanguageId());
			CountryLanguages relacion = new CountryLanguages();

			relacion.setId(id);
			relacion.setOfficial(idiomaOficial);

			tx.commit();// guardamos las modificaciones
		} catch (Exception e) {
			tx.rollback(); // SI ALGO FALLA HACEMOS UN rollback para volver atras
		}

	}

	private static void insertarContinente(EntityManager em, String nombreContinente) {
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();// empezamos la transaccion
			Continents continente = new Continents(nombreContinente);
			em.persist(continente);// es la forma de decirle que estamos creando un objeto nuevo

			tx.commit();// guardamos las modificaciones
		} catch (Exception e) {
			tx.rollback(); // SI ALGO FALLA HACEMOS UN rollback para volver atras
		}
	}

	public static void listadoNombresPaises(EntityManager em) {
		String jpql = "SELECT pais.name FROM Countries pais";
		List<String> listaNombres = em.createQuery(jpql, String.class).getResultList();
		System.out.println("--- Nombres de todos los paises ---");
		for (String nombre : listaNombres) {
			System.out.println(nombre);
		}
		System.out.println("Total de paises: " + listaNombres.size());
	}

	public static void verIdiomas(EntityManager em, String pais) {
		String jpql = "FROM Countries WHERE name = :pais";
		List<Countries> listaPaises = em.createQuery(jpql, Countries.class).setParameter("pais", pais).getResultList();
		if (listaPaises.isEmpty())
			System.out.println("No existe ese país");
		else if (listaPaises.size() != 1)
			System.out.println("Hay mas de un país con el mismo nombre");
		else {
			Countries miPais = (Countries) listaPaises.get(0);
			Set<CountryLanguages> listaIdiomas = miPais.getCountryLanguageses();
			if (listaIdiomas.size() != 0) {
				System.out.println("--- Idiomas de " + pais + " ---");
				for (CountryLanguages fila : listaIdiomas)
					System.out.println(fila.getLanguages().getLanguage());
			} else
				System.out.println("No hay idiomas para " + pais);
		}
	}

}
