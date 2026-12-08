package com.youngs.devilsignup.poker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * 통과할 수 있는 판만 만든다. 52장을 섞어 판을 깔아 보고, 통과할 조합이 없으면 다시 섞는다.
 */
public final class BoardGenerator {

    private static final List<Card> DECK = Arrays.stream(Rank.values())
            .flatMap(rank -> Arrays.stream(Suit.values()).map(suit -> new Card(rank, suit)))
            .toList();

    private final Random random;

    /** 테스트에서는 seed를 고정한 Random을 넣어 항상 같은 판이 나오게 한다. */
    public BoardGenerator(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    public Board generate(HandRank target) {
        List<Card> deck = new ArrayList<>(DECK);
        while (true) {
            Collections.shuffle(deck, random);
            Board board = new Board(
                    deck.subList(0, Board.CARD_COUNT),
                    deck.subList(Board.CARD_COUNT, Board.CARD_COUNT + Board.PUBLIC_CARD_COUNT));
            if (board.canMake(target)) {
                return board;
            }
        }
    }
}
