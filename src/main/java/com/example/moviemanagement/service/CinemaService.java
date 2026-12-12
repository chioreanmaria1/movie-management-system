package com.example.moviemanagement.service;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.*;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;


@Service
public class CinemaService {
    private final BaseRepository<Theatre> theatreRepository;
    private final BaseRepository<Hall> hallRepository;
    private final BaseRepository<Seat> seatRepository;
    private final BaseRepository<Movie> movieRepository;
    private final BaseRepository<Screening> screeningRepository;
    private final BaseRepository<StaffAssignment> staffAssignmentRepository;
    private final BaseRepository<Ticket> ticketRepository;

    public static final List<String> seatRows = new ArrayList<>();  //listele apartin clasei (static)
    public static final List<String> seatColumns = new ArrayList<>();

    public CinemaService(BaseRepository<Theatre> theatreRepository, BaseRepository<Hall> hallRepository, BaseRepository<Seat> seatRepository, BaseRepository<Movie> movieRepository, BaseRepository<Screening> screeningRepository, BaseRepository<StaffAssignment> staffAssignmentRepository, BaseRepository<Ticket> ticketRepository) {
        this.theatreRepository = theatreRepository;
        this.hallRepository = hallRepository;
        this.seatRepository = seatRepository;
        this.movieRepository = movieRepository;
        this.screeningRepository = screeningRepository;
        this.staffAssignmentRepository = staffAssignmentRepository;
        this.ticketRepository = ticketRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady(){
        deactivateExpiredScreenings();
    }

    @Scheduled(fixedRate = 60_000) // rulează la fiecare 60 de secunde (necesită @EnableScheduling pe clasa @SpringBootApplication)
    public void scheduledExpiredScreeningsCleanup() {
        deactivateExpiredScreenings();
    }

    //we create the list of rows and columns
    static{
        for(char character = 'A'; character<='T'; character++){
            seatRows.add(String.valueOf(character));
        }
        for(int i = 1; i<=20; i++){
            seatColumns.add(String.valueOf(i));
        }
    }

    public static int maxHallCapacity(){  //the maximum capacity of any hall
        return seatRows.size()*seatColumns.size();
    }

    public List<String> getSeatRows(){
        return seatRows;
    }

    public List<String> getSeatColumns(){
        return seatColumns;
    }

    private boolean datesOverlap(Screening screening1, Screening screening2){
        Movie movie1 = movieRepository.findById(screening1.getMovieId());
        Movie movie2 = movieRepository.findById(screening2.getMovieId());
        if (movie1 == null || movie2 == null){
            throw BusinessException.getException("movieId", "Movie doesn't exist!");
        }
        LocalDateTime startScreening1 = screening1.getDate();
        LocalDateTime endScreening1 = startScreening1.plusMinutes(movie1.getDurationMin());
        LocalDateTime startScreening2 = screening2.getDate();
        LocalDateTime endScreening2 = startScreening2.plusMinutes(movie2.getDurationMin());

        return startScreening1.isBefore(endScreening2) && startScreening2.isBefore(endScreening1);
    }

    private void theatreValidation(Theatre theatre){
        if(theatre == null){
            throw BusinessException.getException("Theatre cannot be null!");
        }
        if (theatre.getName() == null || theatre.getName().trim().isEmpty()){
            throw BusinessException.getException("name", "Theatre must have a name!");
        }
        if (theatre.getCity() == null || theatre.getCity().trim().isEmpty()){
            throw BusinessException.getException("city", "There must have a city!");
        }
    }

    public void saveTheatre(Theatre theatre){
        theatreValidation(theatre);
        theatreRepository.save(theatre);
    }

    public void updateTheatre(Theatre theatre){
        theatreValidation(theatre);
        if(theatre.getId() == null || theatre.getId().trim().isEmpty()){
            throw BusinessException.getException("Cannot update theatre without a valid id!");
        }
        setTheatreAvailability(theatre.getId(), theatre.isAvailable());
        theatreRepository.update(theatre);
    }

    private void hallValidation(Hall hall, boolean isUpdate){
        if(hall == null){
            throw BusinessException.getException("Hall cannot be null!");
        }

        if (hall.getTheatreId() == null || hall.getTheatreId().trim().isEmpty()) {
            throw BusinessException.getException("theatreId", "Hall must have a theatre!");
        }

        Theatre theatre = theatreRepository.findById(hall.getTheatreId());
        if (theatre == null) {
            throw BusinessException.getException("theatreId", "Theatre does not exist!");
        }

        if ((!isUpdate || hall.isAvailable()) && !theatre.isAvailable()) {
            throw BusinessException.getException("theatreId", "Hall cannot be available because theatre with id " + hall.getTheatreId() + " is not available!");
        }

        if(hall.getName()==null || hall.getName().trim().isEmpty()){
            throw BusinessException.getException("name", "Hall must have a name!");
        }

        int hallCapacity = hall.getCapacity();
        if (hallCapacity<= 0 || hallCapacity > maxHallCapacity()){  //we need to see if the capacity of the hall we want to add is > than the max capacity
            throw BusinessException.getException("capacity", "Hall can't have a capacity <= 0 or greater than the maximum one!");
        }
    }

    public void saveHall(Hall hall){
        hallValidation(hall, false);
        hallRepository.save(hall);
    }

    public void updateHall(Hall hall){
        hallValidation(hall, true);
        if (hall.getId() == null || hall.getId().trim().isEmpty()) {
            throw BusinessException.getException("Cannot update hall without a valid id!");
        }
        if (findHallById(hall.getId()) == null) {
            throw BusinessException.getException("Hall with id " + hall.getId() + " does not exist!");
        }
        setHallAvailability(hall.getId(), hall.isAvailable());
        hallRepository.update(hall);
    }

    private void seatValidation(Seat seat, boolean isUpdate){
        if(seat == null){
            throw BusinessException.getException("Seat cannot be null!");
        }
        if (seat.getHallId() == null || seat.getHallId().trim().isEmpty()) {
            throw BusinessException.getException("hallId", "Seat must have a hall!");
        }

        Hall hall = hallRepository.findById(seat.getHallId());
        if(hall == null){
            throw BusinessException.getException("hallId", "Seat cannot be added because the hall with id "+seat.getHallId()+" does not exist!");
        }

        Theatre theatre = hall.getTheatreId() != null ? theatreRepository.findById(hall.getTheatreId()) : null;
        if (theatre == null) {
            throw BusinessException.getException("hallId", "Theatre for hall with id " + seat.getHallId() + " does not exist!");
        }

        if ((!isUpdate || seat.isAvailable()) && (!hall.isAvailable() || !theatre.isAvailable())) {
            throw BusinessException.getException("Seat cannot be available because hall or theatre is not available!");
        }

        if(seat.getRow() == null || !seatRows.contains(seat.getRow().trim().toUpperCase())){
            throw BusinessException.getException("row", "Row of the seat must be a letter between A and T!");
        }
        if(seat.getColumn() == null || !seatColumns.contains(seat.getColumn().trim())){
            throw BusinessException.getException("column", "Column of the seat must be a number between 1 and 20");
        }
        seat.setRow(seat.getRow().trim().toUpperCase());
        seat.setColumn(seat.getColumn().trim());

        List<Seat> seats = findSeatsByHallId(seat.getHallId());   //seeing if the seat we want to add already exists (the row and column)
        for(Seat otherSeat: seats){
            if(!otherSeat.getId().equals(seat.getId()) && otherSeat.getRow().equals(seat.getRow())&& otherSeat.getColumn().equals(seat.getColumn())){
                throw BusinessException.getException("row", "The seat with row and column "+seat.getRow()+" "+seat.getColumn()+" already exists in the hall!");
            }
        }
    }

    public void saveSeat(Seat seat){
        seatValidation(seat, false);
        Hall hall = hallRepository.findById(seat.getHallId());
        List<Seat> seats = findSeatsByHallId(seat.getHallId());
        if (seats.size() >= hall.getCapacity()) {
            throw BusinessException.getException("Hall is already full!");
        }
        seatRepository.save(seat);
        seatRepository.save(seat);
    }

    public void updateSeat(Seat seat){
        seatValidation(seat, true);
        if (seat == null || seat.getId() == null || seat.getId().trim().isEmpty()) {
            throw BusinessException.getException("Cannot update seat without a valid id!");
        }
        if (findSeatById(seat.getId()) == null) {
            throw BusinessException.getException("Seat with id " + seat.getId() + " does not exist!");
        }
        seatRepository.update(seat);
    }

    private void movieValidation(Movie movie){
        if (movie == null) {
            throw BusinessException.getException("Movie cannot be null!");
        }
        if (movie.getTitle() == null || movie.getTitle().trim().isEmpty()){
            throw BusinessException.getException("title", "Movie must have a name!");
        }
        if (movie.getDurationMin() <= 0){
            throw BusinessException.getException("durationMin", "Duration can't be negative or zero!");
        }
    }

    public void saveMovie(Movie movie){
        movieValidation(movie);
        movieRepository.save(movie);
    }

    public void updateMovie(Movie movie){
        movieValidation(movie);
        if (movie.getId() == null || movie.getId().trim().isEmpty()) {
            throw BusinessException.getException("Cannot update movie without a valid id!");
        }
        if (findMovieById(movie.getId()) == null) {
            throw BusinessException.getException("Movie with id " + movie.getId() + " does not exist!");
        }
        movieRepository.update(movie);
    }

    private void screeningValidation(Screening screening){
        if (screening == null) {
            throw BusinessException.getException("Screening cannot be null!");
        }
        if (screening.getMovieId() == null || screening.getMovieId().trim().isEmpty()) {
            throw BusinessException.getException("movieId", "Screening must have a movieId!");
        }
        if(movieRepository.findById(screening.getMovieId()) ==null) {
            throw BusinessException.getException("movieId", "The movie with id "+ screening.getMovieId()+" does not exist!");
        }
        if (screening.getHallId() == null || screening.getHallId().trim().isEmpty()) {
            throw BusinessException.getException("hallId", "Screening must have a hallId!");
        }
        Hall screeningHall = hallRepository.findById(screening.getHallId());
        if(screeningHall == null ||  screeningHall.isAvailable() == false) {
            throw BusinessException.getException("hallId", "The hall with id "+ screening.getHallId()+" does not exist or is unavailable!");
        }

        if (screening.getDate() == null) {
            throw BusinessException.getException("date", "Screening must have a date!");
        }

        for(Screening object: findScreeningsByHallId(screening.getHallId())){
            if(!object.getId().equals(screening.getId()) && datesOverlap(object, screening)){
                throw BusinessException.getException("date", "Screening date overlaps with the other screenings");
            }
        }
    }

    public void saveScreening(Screening screening){
        screeningValidation(screening);
        screeningRepository.save(screening);
    }

    public void updateScreening(Screening screening){
        screeningValidation(screening);
        if (screening.getId() == null || screening.getId().trim().isEmpty()) {
            throw BusinessException.getException("Cannot update screening without a valid id!");
        }
        Screening existingScreening = findScreeningById(screening.getId());
        if (existingScreening == null) {
            throw BusinessException.getException("Screening with id " + screening.getId() + " does not exist!");
        }
        screeningRepository.update(screening);
        if (!screening.isAvailable()) {
            makeTicketsUnavailable(screening.getId());
        }
    }

    public List<Theatre> findAllTheatres(){
        return theatreRepository.findAll();
    }

    public List<Hall> findAllHalls(){
        return hallRepository.findAll();
    }

    public List<Seat> findAllSeats(){
        return seatRepository.findAll();
    }

    public List<Movie> findAllMovies(){
        return movieRepository.findAll();
    }

    public List<Screening> findAllScreenings(){
        deactivateExpiredScreenings();
        return screeningRepository.findAll();
    }

    public Theatre findTheatreById (String id){
        return theatreRepository.findById(id);
    }

    public Hall findHallById(String id){
        return hallRepository.findById(id);
    }

    public Seat findSeatById(String id){
        return seatRepository.findById(id);
    }

    public Movie findMovieById(String id){
        return movieRepository.findById(id);
    }

    public Screening findScreeningById(String id){
        return screeningRepository.findById(id);
    }

    public List<Hall> findHallsByTheatreId(String id){
        List<Hall> halls = new ArrayList<>();
        for(Hall hall: hallRepository.findAll()){
            if(hall.getTheatreId().equals(id)){
                halls.add(hall);
            }
        }
        return halls;
    }

    public List<Screening> findScreeningsByHallId(String id){
        List<Screening> screenings = new ArrayList<>();
        for(Screening screening: screeningRepository.findAll()){
            if(screening.getHallId().equals(id)){
                screenings.add(screening);
            }
        }
        return screenings;
    }

    public List<Screening> findScreeningsByMovieId(String id){
        List<Screening> screenings = new ArrayList<>();
        for(Screening screening: screeningRepository.findAll()){
            if(screening.getMovieId().equals(id)){
                screenings.add(screening);
            }
        }
        return screenings;
    }

    public List<Seat> findSeatsByHallId(String id){
        List<Seat> seats = new ArrayList<>();
        for(Seat seat: seatRepository.findAll()){
            if(seat.getHallId().equals(id)){
                seats.add(seat);
            }
        }
        return seats;
    }

    public void deleteScreening(String screeningId){
        Screening screening = screeningRepository.findById(screeningId);
        if(screening == null){
            throw BusinessException.getException("You can't delete a screening that doesn't exist!");
        }
        screening.setAvailable(false);
        screeningRepository.update(screening);
        makeTicketsUnavailable(screeningId);
        for (StaffAssignment assignment : staffAssignmentRepository.findAll()) {
            if (assignment != null && screeningId.equals(assignment.getScreeningId())) {
                staffAssignmentRepository.delete(assignment.getId());
            }
        }
    }

    public boolean screeningHasTickets(String screeningId){
        if (screeningId == null) {
            return false;
        }
        for (Ticket ticket: ticketRepository.findAll()){
            if (ticket != null && screeningId.equals(ticket.getScreeningId())){
                return true;
            }
        }
        return false;
    }

    public void deleteMovie(String id){
        if(movieRepository.findById(id) == null){
            throw BusinessException.getException("You can't delete a movie that doesn't exist!");
        }
        if (!findScreeningsByMovieId(id).isEmpty()) {
            throw BusinessException.getException("Movie with id " + id + " cannot be deleted because it has screenings!");
        }
        movieRepository.delete(id);
    }

    public void deleteTheatre(String id){
        Theatre theatre = theatreRepository.findById(id);

        if(theatre == null){
            throw BusinessException.getException("Theatre with id "+id+" doesn't exist!");
        }

        List<Hall> halls = findHallsByTheatreId(id);
        for(Hall hall: halls) {
            List<Seat> seats = findSeatsByHallId(hall.getId());
            for (Seat seat : seats) {
                seatRepository.delete(seat.getId());
            }
            hallRepository.delete(hall.getId());
        }
        theatreRepository.delete(id);
    }

    public void deleteHall(String id){
        Hall hall = hallRepository.findById(id);
        if(hall == null){
            throw BusinessException.getException("Hall with id "+id+" doesn't exist!");
        }

        List<Seat> seats = findSeatsByHallId(hall.getId());
        for (Seat seat : seats) {
            seatRepository.delete(seat.getId());
        }
        hallRepository.delete(hall.getId());
    }

    public void deleteSeat(String id){
        Seat seat = seatRepository.findById(id);
        if(seat == null){
            throw BusinessException.getException("Seat with id "+id+" doesn't exist!");
        }
        seatRepository.delete(seat.getId());
    }

    private boolean isScreeningExpired(Screening screening){  //verificam daca un screening a expirat: incheierea lui e deja in trecut
        if(screening == null || screening.getDate() == null){
            return true;
        }
        Movie movie = screening.getMovieId() !=null ? movieRepository.findById(screening.getMovieId()): null;
        long durationMin = (movie!= null && movie.getDurationMin()>0)? movie.getDurationMin():0L;
        LocalDateTime endMovie = screening.getDate().plusMinutes(durationMin);
        return endMovie.isBefore(LocalDateTime.now());
    }

    public void setSeatAvailability(String seatId, boolean availability){
        Seat seat = seatRepository.findById(seatId);
        if(seat == null){
            throw BusinessException.getException("Seat with id "+seatId+" doesn't exist!");
        }
        seat.setAvailable(availability);
        seatRepository.update(seat);
    }

    public void setHallAvailability(String hallId, boolean availability){
        Hall hall = hallRepository.findById(hallId);
        if(hall == null){
            throw BusinessException.getException("Hall with id "+hallId+" doesn't exist!");
        }

        if(!availability) {
            List<Seat> seats = findSeatsByHallId(hallId);
            for (Seat seat : seats) {
                setSeatAvailability(seat.getId(), availability);
            }
        }
        hall.setAvailable(availability);
        hallRepository.update(hall);
    }

    private void canTheatreBecomeUnavailable(String theatreId){  //verificam daca un theatre poate deveni unavailable; nu poate deveni unavailable daca contine halls ce au screening uri valabile
        for(Hall hall: findHallsByTheatreId(theatreId)){
            if(hall == null || hall.getId() == null){
                continue;
            }
            for(Screening screening: findScreeningsByHallId(hall.getId())){
                if(screening.isAvailable() && !isScreeningExpired(screening)){
                    throw BusinessException.getException("available", "Cannot set theatre unavailable with active or upcoming screenings!");
                }
            }
        }
    }

    public void setTheatreAvailability(String theatreId, boolean availability){
        Theatre theatre = theatreRepository.findById(theatreId);
        if(theatre == null){
            throw BusinessException.getException("Theatre with id "+theatreId+" doesn't exist!");
        }

        if(!availability) {
            canTheatreBecomeUnavailable(theatreId);
            List<Hall> halls = findHallsByTheatreId(theatreId);
            for (Hall hall : halls) {
                setHallAvailability(hall.getId(), availability);
            }
        }
        theatre.setAvailable(availability);
        theatreRepository.update(theatre);
    }

    private void makeTicketsUnavailable(String screeningId){
        if(screeningId == null){
            return;
        }
        ticketRepository.findAll().stream()
                .filter(ticket -> ticket != null && screeningId.equals(ticket.getScreeningId()))
                .forEach(ticket -> {
                    ticket.setAvailable(false);
                    ticketRepository.update(ticket);
                });
    }

    public int deactivateExpiredScreenings(){
        int deactivatedCount = 0;
        List<Screening> screenings = new ArrayList<>(screeningRepository.findAll());

        for (Screening screening : screenings) {
            if (screening == null || screening.getId() == null) {
                continue;
            }
            if (screening.isAvailable() && isScreeningExpired(screening)) {
                screening.setAvailable(false);
                screeningRepository.update(screening);
                makeTicketsUnavailable(screening.getId());
                deactivatedCount++;
            }
        }
        return deactivatedCount;
    }

    public Screening duplicateScreeningForNextWeek(String screeningId){
        Screening screening = screeningRepository.findById(screeningId);
        if(screening == null){
            throw BusinessException.getException("Screening does not exist");
        }
        if(screening.getDate()==null){
            throw BusinessException.getException("Cannot duplicate a screening without a date!");
        }
        LocalDateTime nextWeekDate = screening.getDate().plusWeeks(1);
        Screening newScreening = new Screening(UUID.randomUUID().toString(),
                screening.getHallId(),
                screening.getMovieId(),
                nextWeekDate,
                null,
                null);
        newScreening.setAvailable(true);
        saveScreening(newScreening);
        return newScreening;
    }

//se creeaza map uri in care numele field ului e asociat cu un Comparator<EntityType (de ex Theatre)>
    private static final Map<String, Comparator<Theatre>> theatreComparators = Map.of(
            "name", Comparator.comparing(  //compara doua theatres dupa valoarea intoarsa de getName()
                    Theatre::getName,
                    Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)  //daca un nume e null, il pune primul, daca nu se sorteaza alfabetic INCASESENSITIVE (nu tine cont de litere mari/mici)
            ),
            "city", Comparator.comparing(Theatre::getCity, Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER))
    );

    private static final Map<String, Comparator<Hall>> hallComparators = Map.of(
            "name", Comparator.comparing(
                    Hall::getName,
                    Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)
            ),
            "capacity", Comparator.comparingInt(Hall::getCapacity)
    );

    private static Comparator<Seat> columnComparator() {  //pentru ca column e un String
        return Comparator.comparing(
                (Seat seat) -> {
                    String col = seat.getColumn();
                    if (col == null || col.isBlank()) {
                        return null;
                    }
                    try {
                        return Integer.parseInt(col.trim());
                    } catch (NumberFormatException e) {
                        return null;
                    }
                },
                Comparator.nullsFirst(Comparator.naturalOrder())
        );
    }

    private static final Map<String, Comparator<Seat>> seatComparators = Map.of(
            "row", Comparator.comparing(
                    Seat::getRow,
                    Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)
            ),
            "column", columnComparator()
    );

    private final Map<String, Comparator<Screening>> screeningComparators = Map.of(
            "date", Comparator.comparing(
                    Screening::getDate,
                    Comparator.nullsFirst(Comparator.naturalOrder())
            ),
            "movie", Comparator.comparing(
                    (Screening screening) -> {
                        Movie movie = findMovieById(screening.getMovieId());
                        return movie != null ? movie.getTitle() : null;
                    },
                    Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)
            )
    );

    private static final Map<String, Comparator<Movie>> movieComparators = Map.of(
            "title", Comparator.comparing(
                    Movie::getTitle,
                    Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)
            ),
            "durationMin", Comparator.comparingInt(Movie::getDurationMin)
    );

    //pentru a nu duplica cod, am facut o metoda generica care returneaza un comparator
    public <T> Comparator<T> getComparator(String sortField, String sortType, Map<String, Comparator<T>> comparatorsByField) {
        if (sortField == null || sortField.isBlank()) {
            return null;
        }

        Comparator<T> comparator = comparatorsByField.get(sortField); //returneaza comparator pt field ul dat (get e o metoda a interfetei Map, cauta in map cheia sortField si intoarce valoarea asociata ei, adica un Comparator)
        if (comparator == null) {
            throw BusinessException.getException("Invalid sortField parameter: " + sortField);
        }

        return "desc".equalsIgnoreCase(sortType) ? comparator.reversed() : comparator;
    }

    //pt a nu duplica cod, am facut o functie generica de sortEntity
    public <T> List<T> sortEntities(List<T> entities, String sortField, String sortType, Map<String, Comparator<T>> comparatorsOfEntity){
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }
        Comparator<T> comparator = getComparator(sortField, sortType, comparatorsOfEntity);  //apelam functia care ne returneaza comparatorul de care avem nevoie
        if (comparator == null) {
            return entities.stream()
                    .filter(Objects::nonNull)  //elimina elementele = null
                    .toList();
        }
        return entities.stream()
                .filter(Objects::nonNull)
                .sorted(comparator) //sorteaza dp comparatorul nostru
                .toList();
    }

    public List<Theatre> findAllTheatresSorted(String sortField, String sortType){
        return sortEntities(findAllTheatres(), sortField, sortType, theatreComparators);
    }

    public List<Hall> findAllHallsSorted(String sortField, String sortType){
        return sortEntities(findAllHalls(), sortField, sortType, hallComparators);
    }

    public List<Seat> findAllSeatsSorted(String sortField, String sortType){
        return sortEntities(findAllSeats(), sortField, sortType, seatComparators);
    }

    public List<Screening> findAllScreeningsSorted(String sortField, String sortType){
        return sortEntities(findAllScreenings(), sortField, sortType, screeningComparators);
    }

    public List<Movie> findAllMoviesSorted(String sortField, String sortType){
        return sortEntities(findAllMovies(), sortField, sortType, movieComparators);
    }

    public <T> Predicate<T> combinePredicates(List<Predicate<T>> predicates){
        if(predicates == null || predicates.isEmpty()){  //nu exista niciun filtru adaugat
            return item -> true;  //o expresie lambda, item e o instanta a tipului T (de ex "Theatre"); este o regulă de filtrare care spune: „lasă să treacă orice obiect (item)
        }
        return predicates.stream()
                .filter(Objects::nonNull)
                .reduce(item -> true, Predicate::and);//le combina pe toate pornind de la true
    }

    public <T> void addContainsIgnoreCase(List<Predicate<T>> predicates, Function<T,String> getter, String searchedTerm){
        if (searchedTerm == null || searchedTerm.isBlank()) {
            return;
        }
        String modifiedTerm = searchedTerm.trim().toLowerCase();
        predicates.add(item->{String value = getter.apply(item); return value!=null && value.toLowerCase().contains(modifiedTerm);});
    }

    public <T, V> void addEqualsFilter(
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

    private Predicate<Theatre> getFilterPredicate(String name, String city) {
        List<Predicate<Theatre>> predicates = new ArrayList<>();
        addContainsIgnoreCase(predicates, Theatre::getName, name);
        addContainsIgnoreCase(predicates, Theatre::getCity, city);
        return combinePredicates(predicates);
    }

    public List<Theatre> findFilteredTheatres(String name, String city) {
        return findAllTheatres().stream()
                .filter(getFilterPredicate(name, city))
                .toList();
    }

    public List<Theatre> findAllFilteredSortedTheatres(String name, String city, String sortBy, String sortType) {
        return sortEntities(findFilteredTheatres(name, city), sortBy, sortType, theatreComparators);
    }

    public List<Theatre> findAllFilterdSortedTheatres(String name, String city, String sortBy, String sortType) {
        List<Theatre> filtered = findFilteredTheatres(name, city);
        return sortEntities(filtered, sortBy, sortType, theatreComparators);
    }


    private Predicate<Hall> getHallFilterPredicate(String name, Integer minCapacity, Integer maxCapacity) {
        List<Predicate<Hall>> predicates = new ArrayList<>();
        addContainsIgnoreCase(predicates, Hall::getName, name);
        if (minCapacity != null) {
            predicates.add(hall -> hall.getCapacity() >= minCapacity);
        }
        if (maxCapacity != null) {
            predicates.add(hall -> hall.getCapacity() <= maxCapacity);
        }
        return combinePredicates(predicates);
    }

    public List<Hall> findFilteredHalls(String name, Integer minCapacity, Integer maxCapacity) {
        return findAllHalls().stream()
                .filter(getHallFilterPredicate(name, minCapacity, maxCapacity))
                .toList();
    }

    public List<Hall> findAllFilteredSortedHalls(String name, Integer minCapacity, Integer maxCapacity, String sortBy, String sortType) {
        return sortEntities(findFilteredHalls(name, minCapacity, maxCapacity), sortBy, sortType, hallComparators);
    }

    private Predicate<Seat> getSeatFilterPredicate(String hallId, String row, String column) {
        List<Predicate<Seat>> predicates = new ArrayList<>();
        addEqualsFilter(predicates, Seat::getHallId, hallId);
        addContainsIgnoreCase(predicates, Seat::getRow, row);
        addContainsIgnoreCase(predicates, Seat::getColumn, column);
        return combinePredicates(predicates);
    }

    public List<Seat> findFilteredSeats(String hallId, String row, String column) {
        return findAllSeats().stream()
                .filter(getSeatFilterPredicate(hallId, row, column))
                .toList();
    }

    public List<Seat> findAllFilteredSortedSeats(String hallId, String row, String column, String sortField, String sortType) {
        return sortEntities(findFilteredSeats(hallId, row, column), sortField, sortType,seatComparators);
    }

    private Predicate<Screening> getScreeningFilterPredicate(String movie, String theatreId) {
        List<Predicate<Screening>> predicates = new ArrayList<>();
        if (theatreId != null && !theatreId.isBlank()) {
            String targetTheatreId = theatreId.trim();
            predicates.add(screening -> {
                if (screening == null || screening.getHallId() == null) {
                    return false;
                }
                Hall hall = findHallById(screening.getHallId());
                return hall != null && Objects.equals(hall.getTheatreId(), targetTheatreId);
            });
        }

        if (movie != null && !movie.isBlank()) {
            String searchedTerm = movie.trim().toLowerCase();
            predicates.add(screening -> {
                Movie foundMovie = findMovieById(screening.getMovieId());
                return foundMovie != null
                        && foundMovie.getTitle() != null
                        && foundMovie.getTitle().toLowerCase().contains(searchedTerm);
            });
        }

        return combinePredicates(predicates);
    }

    public List<Screening> findFilteredScreenings(String movie, String theatreId) {
        return findAllScreenings().stream()
                .filter(getScreeningFilterPredicate(movie, theatreId))
                .toList();
    }

    public List<Screening> findAllFilteredSortedScreenings(String movie, String theatreId, String sortField, String sortType) {
        return sortEntities(findFilteredScreenings(movie, theatreId), sortField, sortType, screeningComparators);
    }

    private Predicate<Movie> getMovieFilterPredicate(String title, Genre genre) {
        List<Predicate<Movie>> predicates = new ArrayList<>();
        addContainsIgnoreCase(predicates, Movie::getTitle, title);
        addEqualsFilter(predicates, Movie::getGenre, genre);
        return combinePredicates(predicates);
    }

    public List<Movie> findFilteredMovies(String title, Genre genre) {
        return findAllMovies().stream()
                .filter(getMovieFilterPredicate(title, genre))
                .toList();
    }

    public List<Movie> findAllFilteredSortedMovies(String title, Genre genre, String sortField, String sortType) {
        return sortEntities(findFilteredMovies(title, genre), sortField, sortType, movieComparators);
    }
}