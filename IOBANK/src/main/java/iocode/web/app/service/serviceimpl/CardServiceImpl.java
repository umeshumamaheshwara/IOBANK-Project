package iocode.web.app.service.serviceimpl;

import iocode.web.app.dto.responsedto.CardResponseDto;
import iocode.web.app.entity.Card;
import iocode.web.app.entity.User;
import iocode.web.app.entity.Transaction;
import iocode.web.app.entity.Type;
import iocode.web.app.entity.Status;
import iocode.web.app.repository.CardRepository;
import iocode.web.app.repository.UserRepository;
import iocode.web.app.repository.TransactionRepository;
import iocode.web.app.service.CardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;

    private final UserRepository userRepository;

    private final TransactionRepository transactionRepository;


    // =========================================================
    // GET CARD
    // =========================================================

    @Override
    public CardResponseDto getCard(String uid) {

        log.info("Fetching card for user: {}", uid);

        Card card = cardRepository.findByOwnerUid(uid)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Card not found for user: " + uid
                        )
                );

        return new CardResponseDto(
                card.getCardId(),
                card.getCardNumber(),
                card.getCardHolder(),
                card.getBalance(),
                card.getIss(),
                card.getUpdatedAt(),
                card.getExp(),
                card.getBillingAddress(),
                card.getGender()
        );
    }


    // =========================================================
    // CREATE CARD
    // =========================================================

    @Override
    @Transactional
    public CardResponseDto createCard(
            BigDecimal amount,
            String uid) {

        log.info(
                "Creating card. userId={}, initialBalance={}",
                uid,
                amount
        );

        // allow null -> zero, but disallow negative initial balance
        if (amount == null) {
            amount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        } else {
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Initial amount must be >= 0");
            }
            amount = amount.setScale(2, RoundingMode.HALF_UP);
        }

        // ensure user exists and set owner
        User user = userRepository.findByUid(uid)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + uid));

        // prevent duplicate card for a user
        if (cardRepository.findByOwnerUid(uid).isPresent()) {
            throw new IllegalArgumentException("User already has a card");
        }

        // create card and set owner reference
        Card card = Card.builder()
                .cardNumber(generateCardNumber())
                .cardHolder(user.getUsername() != null ? user.getUsername() : uid)
                .balance(amount)
                .owner(user)
                .build();

        Card savedCard = cardRepository.save(card);

        log.info(
                "Card created successfully. cardId={}, userId={}",
                savedCard.getCardId(),
                uid
        );

        return new CardResponseDto(
                savedCard.getCardId(),
                savedCard.getCardNumber(),
                savedCard.getCardHolder(),
                savedCard.getBalance(),
                savedCard.getIss(),
                savedCard.getUpdatedAt(),
                savedCard.getExp(),
                savedCard.getBillingAddress(),
                savedCard.getGender()
        );
    }


    // =========================================================
    // CREDIT CARD
    // =========================================================

    @Override
    @Transactional
    public CardResponseDto creditCard(
            BigDecimal amount,
            String uid) {

        log.info(
                "Credit card request. userId={}, amount={}",
                uid,
                amount
        );

        validateAmount(amount); // amount must be > 0
        amount = amount.setScale(2, RoundingMode.HALF_UP);

        Card card = cardRepository.findByOwnerUid(uid)
                .orElseThrow(() -> new IllegalArgumentException("Card not found for user: " + uid));

        BigDecimal currentBalance = card.getBalance() == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : card.getBalance().setScale(2, RoundingMode.HALF_UP);

        card.setBalance(currentBalance.add(amount));

        Card savedCard = cardRepository.save(card);

        // record transaction
        Transaction tx = Transaction.builder()
                .amount(amount)
                .type(Type.CREDIT)
                .status(Status.COMPLETED)
                .card(savedCard)
                .owner(savedCard.getOwner())
                .receiver(savedCard.getCardId())
                .build();
        transactionRepository.save(tx);

        log.info(
                "Card credited successfully. cardId={}, amount={}, newBalance={}",
                savedCard.getCardId(),
                amount,
                savedCard.getBalance()
        );

        return new CardResponseDto(
                savedCard.getCardId(),
                savedCard.getCardNumber(),
                savedCard.getCardHolder(),
                savedCard.getBalance(),
                savedCard.getIss(),
                savedCard.getUpdatedAt(),
                savedCard.getExp(),
                savedCard.getBillingAddress(),
                savedCard.getGender()
        );
    }


    // =========================================================
    // DEBIT CARD
    // =========================================================

    @Override
    @Transactional
    public CardResponseDto debitCard(BigDecimal amount, String uid) {

        log.info(
                "Debit card request. userId={}, amount={}",
                uid,
                amount
        );

        validateAmount(amount); // amount must be > 0
        amount = amount.setScale(2, RoundingMode.HALF_UP);

        Card card = cardRepository.findByOwnerUid(uid)
                .orElseThrow(() -> new IllegalArgumentException("Card not found for user: " + uid));

        BigDecimal currentBalance = card.getBalance() == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : card.getBalance().setScale(2, RoundingMode.HALF_UP);

        if (currentBalance.compareTo(amount) < 0) {
            // record failed transaction
            Transaction failedTx = Transaction.builder()
                    .amount(amount)
                    .type(Type.DEBIT)
                    .status(Status.FAILED)
                    .card(card)
                    .owner(card.getOwner())
                    .receiver(card.getCardId())
                    .build();
            transactionRepository.save(failedTx);

            throw new IllegalArgumentException("Insufficient card balance");
        }

        card.setBalance(currentBalance.subtract(amount));

        Card savedCard = cardRepository.save(card);

        // record successful debit
        Transaction tx = Transaction.builder()
                .amount(amount)
                .type(Type.DEBIT)
                .status(Status.COMPLETED)
                .card(savedCard)
                .owner(savedCard.getOwner())
                .receiver(savedCard.getCardId())
                .build();
        transactionRepository.save(tx);

        log.info(
                "Card debited successfully. cardId={}, amount={}, newBalance={}",
                savedCard.getCardId(),
                amount,
                savedCard.getBalance()
        );

        return new CardResponseDto(
                savedCard.getCardId(),
                savedCard.getCardNumber(),
                savedCard.getCardHolder(),
                savedCard.getBalance(),
                savedCard.getIss(),
                savedCard.getUpdatedAt(),
                savedCard.getExp(),
                savedCard.getBillingAddress(),
                savedCard.getGender()
        );
    }


    // =========================================================
    // VALIDATE AMOUNT
    // =========================================================

    private void validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }
    }


    // =========================================================
    // GENERATE CARD NUMBER
    // =========================================================

    private long generateCardNumber() {
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder(16);
        long cardNumber;
        do {
            sb.setLength(0);
            for (int i = 0; i < 16; i++) {
                sb.append(rnd.nextInt(10));
            }
            cardNumber = Long.parseLong(sb.toString());
        } while (cardRepository.existsByCardNumber(cardNumber));
        return cardNumber;
    }
}