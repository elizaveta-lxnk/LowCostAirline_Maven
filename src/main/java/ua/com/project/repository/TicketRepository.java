package ua.com.project.repository;

import ua.com.project.config.Factory;
import ua.com.project.dao.TicketDao;
import ua.com.project.entity.Flight;
import ua.com.project.entity.Ticket;

import javax.persistence.EntityManager;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class TicketRepository implements TicketDao {

    @Override
    public void save(Ticket entity) {
        EntityManager em = Factory.getEntityManager();
        em.getTransaction().begin();

        // Автоматично збільшуємо кількість заброньованих місць на рейсі при купівлі квитка
        Flight flight = em.find(Flight.class, entity.getFlight().getId());
        if (flight != null) {
            flight.setBookedSeats(flight.getBookedSeats() + 1);
            em.merge(flight);
        }

        em.persist(entity);
        em.getTransaction().commit();
        em.close();
    }

    @Override
    public void update(Ticket entity) {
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
        Ticket ticket = em.find(Ticket.class, id);
        if (ticket != null) {
            // Якщо квиток скасовують, зменшуємо кількість зайнятих місць
            Flight flight = ticket.getFlight();
            flight.setBookedSeats(flight.getBookedSeats() - 1);
            em.merge(flight);
            em.remove(ticket);
        }
        em.getTransaction().commit();
        em.close();
    }

    @Override
    public Ticket findById(Long id) {
        EntityManager em = Factory.getEntityManager();
        Ticket ticket = em.find(Ticket.class, id);
        em.close();
        return ticket;
    }

    @Override
    public List<Ticket> findAll() {
        EntityManager em = Factory.getEntityManager();
        List<Ticket> tickets = em.createQuery("FROM Ticket", Ticket.class).getResultList();
        em.close();
        return tickets;
    }

    // ==========================================
    // ЛАБОРАТОРНІ ЗАВДАННЯ: СКЛАДНІ ЗАПИТИ (Native SQL та HQL)
    // ==========================================

    /**
     * Завдання 7: Метод з використанням NATIVE SQL.
     * Отримує суму, яку конкретний клієнт витратив на квитки.
     */
    public Double getTotalSpentByClientNativeSql(Long clientId) {
        EntityManager em = Factory.getEntityManager();
        // Чистий SQL запит до таблиці tickets
        String sql = "SELECT SUM(final_price) FROM tickets WHERE client_id = :id";

        Double total = (Double) em.createNativeQuery(sql)
                .setParameter("id", clientId)
                .getSingleResult();

        em.close();
        return total != null ? total : 0.0;
    }

    /**
     * Завдання 8: Метод з використанням HQL.
     * Отримує список квитків на рейс, де пасажири взяли багаж.
     */
    public List<Ticket> findTicketsWithBaggageHql(Long flightId) {
        EntityManager em = Factory.getEntityManager();
        // HQL працює з класами Java (Ticket), а не з таблицями в БД
        String hql = "FROM Ticket t WHERE t.flight.id = :flightId AND t.hasBaggage = true";

        List<Ticket> tickets = em.createQuery(hql, Ticket.class)
                .setParameter("flightId", flightId)
                .getResultList();

        em.close();
        return tickets;
    }

    /**
     * Метод для РОЗРАХУНКУ ДИНАМІЧНОЇ ЦІНИ (Логіка Лоукосту)
     * Правило: Базова ціна + багаж (40$) + пріоритет (20$).
     * Якщо до рейсу менше 3 днів — ціна зростає на 50%.
     * Якщо літак заповнений більше ніж на 70% — ціна зростає на 30%.
     */
    public Double calculateDynamicPrice(Flight flight, boolean hasBaggage, boolean hasPriority) {
        double price = flight.getBasePrice();

        // Додаткові послуги
        if (hasBaggage) {
            price += 40.0; // Багаж коштує фіксовано
        }
        if (hasPriority) {
            price += 20.0; // Пріоритетна посадка
        }

        // Перевірка наближення дати рейсу (менше 3 днів / 72 годин)
        long hoursToDeparture = Duration.between(LocalDateTime.now(), flight.getDepartureTime()).toHours();
        if (hoursToDeparture > 0 && hoursToDeparture <= 72) {
            price += flight.getBasePrice() * 0.50; // +50% від базової ціни
        }

        // Перевірка наповненості літака (більше 70%)
        double fullness = (double) flight.getBookedSeats() / flight.getTotalSeats();
        if (fullness >= 0.70) {
            price += flight.getBasePrice() * 0.30; // +30% від базової ціни
        }

        return price;
    }
}