package ua.com.project.entity;

import javax.persistence.*;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "flight_id", nullable = false) // Зв'язок з таблицею рейсів
    private Flight flight;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false) // Зв'язок з таблицею клієнтів
    private Client client;

    @Column(name = "has_baggage", nullable = false)
    private Boolean hasBaggage;

    @Column(name = "has_priority", nullable = false)
    private Boolean hasPriority;

    @Column(name = "final_price", nullable = false)
    private Double finalPrice;

    public Ticket() {}

    public Ticket(Flight flight, Client client, Boolean hasBaggage, Boolean hasPriority, Double finalPrice) {
        this.flight = flight;
        this.client = client;
        this.hasBaggage = hasBaggage;
        this.hasPriority = hasPriority;
        this.finalPrice = finalPrice;
    }

    // Геттери та Сеттери
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Flight getFlight() { return flight; }
    public void setFlight(Flight flight) { this.flight = flight; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Boolean getHasBaggage() { return hasBaggage; }
    public void setHasBaggage(Boolean hasBaggage) { this.hasBaggage = hasBaggage; }

    public Boolean getHasPriority() { return hasPriority; }
    public void setHasPriority(Boolean hasPriority) { this.hasPriority = hasPriority; }

    public Double getFinalPrice() { return finalPrice; }
    public void setFinalPrice(Double finalPrice) { this.finalPrice = finalPrice; }
}