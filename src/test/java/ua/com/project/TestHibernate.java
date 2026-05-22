package ua.com.project;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ua.com.project.config.Factory;
import ua.com.project.entity.Client;
import ua.com.project.entity.Flight;
import ua.com.project.entity.Ticket;
import ua.com.project.repository.ClientRepository;
import ua.com.project.repository.FlightRepository;
import ua.com.project.repository.TicketRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestHibernate {

    private static ClientRepository clientRepository;
    private static FlightRepository flightRepository;
    private static TicketRepository ticketRepository;

    @BeforeAll
    public static void setup() {
        // Ініціалізуємо наші репозиторії перед запуском тестів
        clientRepository = new ClientRepository();
        flightRepository = new FlightRepository();
        ticketRepository = new TicketRepository();
    }

    @Test
    public void testFullAirlineWorkflow() {
        // 1. Створюємо та зберігаємо тестового клієнта
        Client client = new Client("Вікторія", "Войтек", "vika" + System.currentTimeMillis() + "@example.com");
        clientRepository.save(client);
        assertNotNull(client.getId(), "Клієнт повинен отримати ID після збереження");

        // 2. Створюємо тестовий рейс (базова ціна 100$, виліт через 2 дні — тобто діє націнка за терміновість!)
        Flight flight = new Flight("PQ-404", LocalDateTime.now().plusDays(2), 100.0, 180);
        flightRepository.save(flight);
        assertNotNull(flight.getId(), "Рейс повинен отримати ID після збереження");

        // 3. Розраховуємо динамічну ціну квитка (з багажем та пріоритетом)
        // Логіка: 100 (база) + 40 (багаж) + 20 (пріоритет) + 50 (50% націнка за виліт через 2 дні) = 210$
        Double expectedPrice = ticketRepository.calculateDynamicPrice(flight, true, true);
        assertEquals(210.0, expectedPrice, "Розрахунок ціни лоукосту працює некоректно");

        // 4. Купуємо (зберігаємо) квиток
        Ticket ticket = new Ticket(flight, client, true, true, expectedPrice);
        ticketRepository.save(ticket);
        assertNotNull(ticket.getId(), "Квиток повинен успішно зберегтися");

        // 5. ТЕСТ ЗАВДАННЯ 7 (Native SQL): Перевіряємо суму, витрачену клієнтом
        Double totalSpent = ticketRepository.getTotalSpentByClientNativeSql(client.getId());
        assertEquals(210.0, totalSpent, "Метод Native SQL повернув неправильну суму");

        // 6. ТЕСТ ЗАВДАННЯ 8 (HQL): Шукаємо всі квитки з багажем на цей рейс
        List<Ticket> ticketsWithBaggage = ticketRepository.findTicketsWithBaggageHql(flight.getId());
        assertFalse(ticketsWithBaggage.isEmpty(), "Метод HQL не знайшов квитки з багажем");
        assertEquals(1, ticketsWithBaggage.size());

        System.out.println("=== ЛАБОРАТОРНА РОБОТА УСПІШНО ПРОЙШЛА ВСІ ТЕСТИ! ===");
        System.out.println("Клієнт витратив (Native SQL): " + totalSpent + "$");
        System.out.println("Знайдено квитків з багажем (HQL): " + ticketsWithBaggage.size());
    }

    @AfterAll
    public static void tearDown() {
        // Закриваємо фабрику Hibernate після завершення тестів
        Factory.close();
    }
}