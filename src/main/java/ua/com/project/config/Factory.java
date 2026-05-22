package ua.com.project.config;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class Factory {

    // Створюємо фабрику, яка читає налаштування з persistence.xml (блок AirlinePU)
    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("AirlinePU");

    // Метод, який буде повертати нам сесію зв'язку з БД
    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    // Метод для закриття фабрики при виході з програми
    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}