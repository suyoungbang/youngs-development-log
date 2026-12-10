package com.youngs.devilsignup.formula;

/** 키패드 방해(섞기, 글자 숨기기)는 화면에서만 하므로 여기에는 칸 수만 있다. */
public enum FormulaDifficulty {
    EASY(5),
    NORMAL(6),
    HARD(7);

    private final int length;

    FormulaDifficulty(int length) {
        this.length = length;
    }

    public int length() {
        return length;
    }
}
