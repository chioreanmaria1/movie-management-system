package com.example.moviemanagement.util;

import com.example.moviemanagement.exception.BusinessException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class SortUtils {
    private SortUtils() {}

    public static <T> Comparator<T> getComparator(
            String sortField,
            String sortType,
            Map<String, Comparator<T>> comparatorsByField
    ) {
        if (sortField == null || sortField.isBlank()) {
            return null;
        }

        Comparator<T> comparator = comparatorsByField.get(sortField);
        if (comparator == null) {
            throw BusinessException.getException("Invalid sortField parameter: " + sortField);
        }

        return "desc".equalsIgnoreCase(sortType) ? comparator.reversed() : comparator;
    }

    public static <T> List<T> sortEntities(
            List<T> entities,
            String sortField,
            String sortType,
            Map<String, Comparator<T>> comparatorsOfEntity
    ) {
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }
        Comparator<T> comparator = getComparator(sortField, sortType, comparatorsOfEntity);
        if (comparator == null) {
            return entities.stream()
                    .filter(Objects::nonNull)
                    .toList();
        }
        return entities.stream()
                .filter(Objects::nonNull)
                .sorted(comparator)
                .toList();
    }
}
