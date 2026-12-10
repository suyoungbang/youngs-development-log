package com.youngs.devilsignup.memorypoker;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.youngs.devilsignup.poker.Card;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** 카드 목록을 DB에는 "AS,10H,QD"처럼 쉼표로 이은 문자열 한 칸으로 저장한다. */
@Converter
public class CardListConverter implements AttributeConverter<List<Card>, String> {

    private static final String SEPARATOR = ",";

    @Override
    public String convertToDatabaseColumn(List<Card> cards) {
        return cards.stream().map(Card::code).collect(Collectors.joining(SEPARATOR));
    }

    @Override
    public List<Card> convertToEntityAttribute(String column) {
        return Arrays.stream(column.split(SEPARATOR)).map(Card::fromCode).toList();
    }
}
