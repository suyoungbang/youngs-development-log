package com.youngs.devilsignup.poker;

import static com.youngs.devilsignup.poker.TestCards.cards;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class BoardTest {

    // 공개 카드가 2, 7, K라서, 판에서 2장을 골라도 투페어 이상은 나올 수 없다.
    // 판에 2, 7, K가 없고, 공개 카드 무늬가 모두 달라서 플러시도, 2와 7과 K로는 스트레이트도 안 된다.
    private static final String NO_TWO_PAIR_CARDS =
            "3S 3H 4S 4H 5S 5H 6S 6H 8S 8H 9S 9H 10S 10H JS JH";
    private static final String NO_TWO_PAIR_PUBLIC = "2S 7H KD";

    @Test
    void 판에서_2장을_골라_통과_조건_이상을_만들_수_있으면_true() {
        Board board = new Board(cards(NO_TWO_PAIR_CARDS), cards(NO_TWO_PAIR_PUBLIC));

        assertThat(board.canMake(HandRank.ONE_PAIR)).isTrue();
    }

    @Test
    void 어떤_2장을_골라도_통과_조건에_못_미치면_false() {
        Board board = new Board(cards(NO_TWO_PAIR_CARDS), cards(NO_TWO_PAIR_PUBLIC));

        assertThat(board.canMake(HandRank.TWO_PAIR)).isFalse();
    }

    @Test
    void 공개_카드와_판의_카드를_합쳐서_판정한다() {
        // 판의 7D와 KC를 고르면 공개 카드 7H, KD와 함께 투페어
        Board board = new Board(
                cards("3S 3H 4S 4H 5S 5H 6S 6H 8S 8H 9S 9H 10S 10H 7D KC"),
                cards(NO_TWO_PAIR_PUBLIC));

        assertThat(board.canMake(HandRank.TWO_PAIR)).isTrue();
    }

    @Test
    void 판은_16장_공개_카드는_3장이어야_한다() {
        assertThatThrownBy(() -> new Board(
                cards("3S 3H 4S 4H 5S 5H 6S 6H 8S 8H 9S 9H 10S 10H JS"), cards(NO_TWO_PAIR_PUBLIC)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Board(cards(NO_TWO_PAIR_CARDS), cards("2S 7H")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 판과_공개_카드에_같은_카드가_있으면_에러() {
        assertThatThrownBy(() -> new Board(cards(NO_TWO_PAIR_CARDS), cards("3S 7H KD")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 판에서_고른_2장과_공개_카드_3장으로_5장을_만든다() {
        Board board = new Board(cards(NO_TWO_PAIR_CARDS), cards(NO_TWO_PAIR_PUBLIC));

        assertThat(board.hand(0, 15)).containsExactlyElementsOf(cards("2S 7H KD 3S JH"));
    }

    @Test
    void 고른_위치가_판_밖이거나_같은_자리면_에러() {
        Board board = new Board(cards(NO_TWO_PAIR_CARDS), cards(NO_TWO_PAIR_PUBLIC));

        assertThatThrownBy(() -> board.hand(-1, 3)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> board.hand(3, 16)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> board.hand(5, 5)).isInstanceOf(IllegalArgumentException.class);
    }
}
