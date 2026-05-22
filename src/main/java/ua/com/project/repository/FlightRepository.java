package ua.com.project.repository;

import ua.com.project.config.Factory;
import ua.com.project.dao.FlightDao;
import ua.com.project.entity.Flight;

import javax.persistence.EntityManager;
import java.util.List;

public class FlightRepository implements FlightDao {

    @Override
    public void save(Flight entity) {
        EntityManager em = Factory.getEntityManager();
        em.getTransaction().begin();
        em.persist(entity);
        em.getTransaction().commit();
        em.close();
    }

    @Override
    public void update(Flight entity) {
        EntityManager em = Factory.getEntityManager();
        em.getTransaction().begin();
        em.merge(entity);
        em.getTransaction().commit();
        em.close();
    }

    @Override
    public void delete(Long id) {
        EntityManager em = Factory.getEntityManager();
        em.getTransaction().begin();
        Flight flight = em.find(Flight.class, id);
        if (flight != null) {
            em.remove(flight);
        }
        em.getTransaction().commit();
        em.close();
    }

    @Override
    public Flight findById(Long id) {
        EntityManager em = Factory.getEntityManager();
        Flight flight = em.find(Flight.class, id);
        em.close();
        return flight;
    }

    @Override
    public List<Flight> findAll() {
        EntityManager em = Factory.getEntityManager();
        List<Flight> flights = em.createQuery("FROM Flight", Flight.class).getResultList();
        em.close();
        return flights;
    }
}