package ua.com.project.repository;

import ua.com.project.config.Factory;
import ua.com.project.dao.ClientDao;
import ua.com.project.entity.Client;

import javax.persistence.EntityManager;
import java.util.List;

public class ClientRepository implements ClientDao {

    @Override
    public void save(Client entity) {
        EntityManager em = Factory.getEntityManager();
        em.getTransaction().begin();
        em.persist(entity); // Збереження об'єкта в БД за допомогою JPA/Hibernate
        em.getTransaction().commit();
        em.close();
    }

    @Override
    public void update(Client entity) {
        EntityManager em = Factory.getEntityManager();
        em.getTransaction().begin();
        em.merge(entity); // Оновлення об'єкта
        em.getTransaction().commit();
        em.close();
    }

    @Override
    public void delete(Long id) {
        EntityManager em = Factory.getEntityManager();
        em.getTransaction().begin();
        Client client = em.find(Client.class, id);
        if (client != null) {
            em.remove(client); // Видалення об'єкта
        }
        em.getTransaction().commit();
        em.close();
    }

    @Override
    public Client findById(Long id) {
        EntityManager em = Factory.getEntityManager();
        Client client = em.find(Client.class, id);
        em.close();
        return client;
    }

    @Override
    public List<Client> findAll() {
        EntityManager em = Factory.getEntityManager();
        // Використовуємо HQL для отримання всіх клієнтів
        List<Client> clients = em.createQuery("FROM Client", Client.class).getResultList();
        em.close();
        return clients;
    }
}