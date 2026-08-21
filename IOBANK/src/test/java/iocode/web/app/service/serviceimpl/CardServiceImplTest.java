package iocode.web.app.service.serviceimpl;

import iocode.web.app.entity.Card;
import iocode.web.app.entity.Status;
import iocode.web.app.entity.Transaction;
import iocode.web.app.entity.Type;
import iocode.web.app.entity.User;
import iocode.web.app.repository.CardRepository;
import iocode.web.app.repository.TransactionRepository;
import iocode.web.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private CardServiceImpl cardService;

    @Captor
    private ArgumentCaptor<Transaction> txCaptor;

    private User user;
    private Card card;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .uid("user-1")
                .username("jdoe")
                .build();

        card = Card.builder()
                .cardId("card-1")
                .cardNumber(4000123412341234L)
                .cardHolder("jdoe")
                .balance(new BigDecimal("100.00"))
                .owner(user)
                .build();
    }

    @Test
    void createCard_withNullAmount_setsZeroAndSaves() {
        when(userRepository.findByUid("user-1")).thenReturn(Optional.of(user));
        when(cardRepository.findByOwnerUid("user-1")).thenReturn(Optional.empty());
        when(cardRepository.save(any(Card.class))).thenAnswer(inv -> inv.getArgument(0));

        var resp = cardService.createCard(null, "user-1");

        assertThat(resp).isNotNull();
        assertThat(resp.getBalance()).isEqualByComparingTo(new BigDecimal("0.00"));
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void creditCard_increasesBalance_andRecordsTransaction() {
        when(cardRepository.findByOwnerUid("user-1")).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        var resp = cardService.creditCard(new BigDecimal("25.50"), "user-1");

        assertThat(resp).isNotNull();
        assertThat(resp.getBalance()).isEqualByComparingTo(new BigDecimal("125.50"));
        verify(transactionRepository).save(txCaptor.capture());
        Transaction captured = txCaptor.getValue();
        assertThat(captured.getType()).isEqualTo(Type.CREDIT);
        assertThat(captured.getStatus()).isEqualTo(Status.COMPLETED);
        assertThat(captured.getAmount()).isEqualByComparingTo(new BigDecimal("25.50"));
    }

    @Test
    void debitCard_decreasesBalance_andRecordsTransaction() {
        when(cardRepository.findByOwnerUid("user-1")).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        var resp = cardService.debitCard(new BigDecimal("40.00"), "user-1");

        assertThat(resp).isNotNull();
        assertThat(resp.getBalance()).isEqualByComparingTo(new BigDecimal("60.00"));
        verify(transactionRepository).save(txCaptor.capture());
        Transaction captured = txCaptor.getValue();
        assertThat(captured.getType()).isEqualTo(Type.DEBIT);
        assertThat(captured.getStatus()).isEqualTo(Status.COMPLETED);
        assertThat(captured.getAmount()).isEqualByComparingTo(new BigDecimal("40.00"));
    }

    @Test
    void debitCard_insufficient_throwsAndRecordsFailedTransaction() {
        when(cardRepository.findByOwnerUid("user-1")).thenReturn(Optional.of(card));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(IllegalArgumentException.class, () -> cardService.debitCard(new BigDecimal("500.00"), "user-1"));

        verify(transactionRepository).save(txCaptor.capture());
        Transaction captured = txCaptor.getValue();
        assertThat(captured.getStatus()).isEqualTo(Status.FAILED);
        assertThat(captured.getType()).isEqualTo(Type.DEBIT);
        assertThat(captured.getAmount()).isEqualByComparingTo(new BigDecimal("500.00"));
    }
}