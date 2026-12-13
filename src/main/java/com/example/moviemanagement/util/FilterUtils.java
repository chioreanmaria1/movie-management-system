package com.example.moviemanagement.util;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

public final class FilterUtils {
    private FilterUtils() {}

    //filtru de tip equals, adauga un filtru la lista de predicate care verifica daca valoarea returnata de getter este egala cu target
    public static <T, V> void addEqualsFilter(
            List<Predicate<T>> predicates,
            Function<T, V> getter,
            V target
    ) {
        if (target == null) {
            return;
        }
        if (target instanceof String str && str.isBlank()) {
            return;
        }
        predicates.add(item -> Objects.equals(getter.apply(item), target));
    }

    //adauga un filtru de tip containsIgnoreCase la lista de predicate
    //verifica daca contine termenul cautat, indiferent de litere mari/mici
    public static <T> void addContainsIgnoreCase(List<Predicate<T>> predicates, Function<T,String> getter, String searchedTerm){
        if (searchedTerm == null || searchedTerm.isBlank()) {
            return;
        }
        String modifiedTerm = searchedTerm.trim().toLowerCase();
        predicates.add(item->{String value = getter.apply(item); return value!=null && value.toLowerCase().contains(modifiedTerm);});
    }

    //combina toate predicatele din lista intr-un singur predicat
    public static <T> Predicate<T> combinePredicates(List<Predicate<T>> predicates){
        if(predicates == null || predicates.isEmpty()){  //nu exista niciun filtru adaugat
            return item -> true;  //o expresie lambda, item e o instanta a tipului T (de ex "Theatre"); este o regulă de filtrare care spune: „lasă să treacă orice obiect (item)
        }
        return predicates.stream()
                .filter(Objects::nonNull)
                .reduce(item -> true, Predicate::and);//le combina pe toate pornind de la true
    }

}





