package ua.com.project.entity;

import javax.persistence.*;

@Entity
@Table(name = "clients") // назва таблиці в MySQL
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Автоінкремент ID в MySQL
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;

    // Обов'язковий пустий конструктор для Hibernate
    public Client() {}

    // Конструктор для зручного створення об'єктів у тестах
    public Client(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    // Геттери та Сеттери (щоб програма могла читати та змінювати дані)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}