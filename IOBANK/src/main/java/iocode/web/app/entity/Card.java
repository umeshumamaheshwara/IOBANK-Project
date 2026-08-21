package iocode.web.app.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String cardId;

    @Column(nullable = false, unique = true)
    private long cardNumber;

    @Version
    private Long version;

    private String cardHolder;
    private BigDecimal balance;

    @CreationTimestamp
    private LocalDate iss;    // issue date

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private LocalDateTime exp;    // expiry date
    private String cvv;
    private String pin;
    private String billingAddress;
    private String password;
    private String gender;
    private List<String> roles;

    @OneToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    @OneToMany(mappedBy = "card", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Transaction> transactions;
}

