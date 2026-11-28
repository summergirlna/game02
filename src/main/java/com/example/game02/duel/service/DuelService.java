package com.example.game02.duel.service;

import com.example.game02.card.repository.CardRepository;
import com.example.game02.duel.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DuelService {

    private final CardRepository cardRepository;

    public DuelState startDuel() {
        return DuelFactory.start(
                cardRepository.createStarterDeck(),
                cardRepository.createStarterDeck()
        );

    }
}
