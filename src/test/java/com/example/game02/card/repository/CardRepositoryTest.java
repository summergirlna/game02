package com.example.game02.card.repository;

import com.example.game02.card.model.CardType;
import com.example.game02.card.model.MonsterCard;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CardRepositoryTest {

    private final CardRepository cardRepository = new CardRepository();

    @Test
    void findAll_returnsAllVol1Cards() {
        assertThat(cardRepository.findAll()).hasSize(40);
    }

    @Test
    void findMonsterCards_returnsMonsterCardsOnly() {
        assertThat(cardRepository.findMonsterCards())
                .hasSize(30)
                .allSatisfy(card -> assertThat(card.getCardType()).isEqualTo(CardType.MONSTER));
    }

    @Test
    void findById_returnsBlackMagician() {
        assertThat(cardRepository.findById("vol1-4041"))
                .isPresent()
                .get()
                .satisfies(
                        card -> {
                            assertThat(card.getName()).isEqualTo("ブラック・マジシャン");
                            assertThat(card).isInstanceOf(MonsterCard.class);
                        });
    }

    @Test
    void createStarterDeck_returns40Cards() {
        assertThat(cardRepository.createStarterDeck()).hasSize(40);
    }

    @Test
    void createStarterDeck_returnsMonsterCardsOnly() {
        assertThat(cardRepository.createStarterDeck())
                .allSatisfy(card -> assertThat(card.getCardType()).isEqualTo(CardType.MONSTER));
    }
}