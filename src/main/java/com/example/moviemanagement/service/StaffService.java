package com.example.moviemanagement.service;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.BaseRepository;
import com.example.moviemanagement.util.FilterUtils;
import com.example.moviemanagement.util.SortUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@Service
public class StaffService {
    public final BaseRepository<SupportStaff> supportStaffRepository;
    public final BaseRepository<TechnicalOperator> technicalOperatorRepository;
    public final BaseRepository<StaffAssignment> staffAssignmentRepository;
    public final BaseRepository<Screening> screeningRepository;
    public final BaseRepository<Hall> hallRepository;

    private static final Map<String, Comparator<SupportStaff>> supportStaffComparators = Map.of(
            "name", Comparator.comparing(
                    SupportStaff::getName,
                    Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)
            ),
            "role", Comparator.comparing(
                    (SupportStaff staff) -> staff.getRole() != null ? staff.getRole().toString() : null,
                    Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)
            )
    );

    private static final Map<String, Comparator<TechnicalOperator>> technicalOperatorComparators = Map.of(
            "name", Comparator.comparing(
                    TechnicalOperator::getName,
                    Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)
            ),
            "specialization", Comparator.comparing(
                    (TechnicalOperator operator) -> operator.getSpecialization() != null
                            ? operator.getSpecialization().toString()
                            : null,
                    Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)
            )
    );

    private final Map<String, Comparator<StaffAssignment>> staffAssignmentComparators = Map.of(
            "hallName", Comparator.comparing(
                    this::getAssignmentHallName,
                    Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)
            ),
            "screeningDate", Comparator.comparing(
                    this::getAssignmentScreeningDate,
                    Comparator.nullsFirst(Comparator.naturalOrder())
            )
    );

    public StaffService(BaseRepository<SupportStaff> supportStaffRepository, BaseRepository<TechnicalOperator> technicalOperatorRepository, BaseRepository<StaffAssignment> staffAssignmentRepository, BaseRepository<Screening> screeningRepository, BaseRepository<Hall> hallRepository) {
        this.supportStaffRepository = supportStaffRepository;
        this.technicalOperatorRepository = technicalOperatorRepository;
        this.staffAssignmentRepository = staffAssignmentRepository;
        this.screeningRepository = screeningRepository;
        this.hallRepository = hallRepository;
    }

    private String getAssignmentHallName(StaffAssignment assignment) {
        if (assignment.getScreeningId() == null) {
            return null;
        }
        Screening screening = screeningRepository.findById(assignment.getScreeningId());
        if (screening == null || screening.getHallId() == null) {
            return null;
        }
        Hall hall = hallRepository.findById(screening.getHallId());
        return hall == null ? null : hall.getName();
    }

    private LocalDateTime getAssignmentScreeningDate(StaffAssignment assignment) {
        Screening screening = getAssignmentScreening(assignment);
        return screening == null ? null : screening.getDate();
    }

    private Screening getAssignmentScreening(StaffAssignment assignment) {
        if (assignment == null || assignment.getScreeningId() == null) {
            return null;
        }
        return screeningRepository.findById(assignment.getScreeningId());
    }

    private String getAssignmentHallId(StaffAssignment assignment) {
        Screening screening = getAssignmentScreening(assignment);
        return screening == null ? null : screening.getHallId();
    }

    private LocalDate getAssignmentScreeningLocalDate(StaffAssignment assignment) {
        LocalDateTime screeningDate = getAssignmentScreeningDate(assignment);
        return screeningDate == null ? null : screeningDate.toLocalDate();
    }

    private LocalTime getAssignmentScreeningLocalTime(StaffAssignment assignment) {
        LocalDateTime screeningDate = getAssignmentScreeningDate(assignment);
        return screeningDate == null
                ? null
                : screeningDate.toLocalTime().truncatedTo(ChronoUnit.MINUTES);
    }

    private String getAssignmentStaffName(StaffAssignment assignment) {
        if (assignment == null || assignment.getStaffId() == null) {
            return null;
        }
        Staff staff = supportStaffRepository.findById(assignment.getStaffId());
        if (staff == null) {
            staff = technicalOperatorRepository.findById(assignment.getStaffId());
        }
        return staff == null ? null : staff.getName();
    }

    private void staffValidation(Staff staff){
        if (staff == null) {
            throw BusinessException.getException("Staff cannot be null!");
        }
        if (staff.getName() == null || staff.getName().trim().isEmpty()){
            throw BusinessException.getException("name", "Staff must have a name!");
        }
        if (staff instanceof SupportStaff){
            if (((SupportStaff) staff).getRole() == null){
                throw BusinessException.getException("role", "Support Staff must have a role!");
            }
            if (technicalOperatorRepository.findById(staff.getId()) != null) {
                throw BusinessException.getException("Id " + staff.getId() + " is already in use!");
            }
        }
        else if (staff instanceof TechnicalOperator){
            if (((TechnicalOperator) staff).getSpecialization() == null){
                throw BusinessException.getException("specialization", "Technical Operator must have a specialization");
            }
            if (supportStaffRepository.findById(staff.getId()) != null){
                throw BusinessException.getException("Id " + staff.getId() + " is already in use!");
            }
        }
        else{
            throw BusinessException.getException("Staff must be either SupportStaff or TechnicalOperator!");
        }
    }

    private void staffAssignmentValidation(StaffAssignment staffAssignment) {
        Staff staff = findStaffById(staffAssignment.getStaffId());
        if (staff == null) {
            throw BusinessException.getException("staffId", "Staff doesn't exist!");
        }
        Screening screening = screeningRepository.findById(staffAssignment.getScreeningId());
        if (screening == null) {
            throw BusinessException.getException("screeningId", "Screening doesn't exist!");
        }
        if (!screening.isAvailable()) {
            throw BusinessException.getException("screeningId", "Screening is unavailable!");
        }
        // Check if the staff member is already assigned to the same screening
        for (StaffAssignment assignment : staffAssignmentRepository.findAll()) {
            if (!assignment.getId().equals(staffAssignment.getId())
                    && assignment.getStaffId().equals(staffAssignment.getStaffId())
                    && assignment.getScreeningId().equals(staffAssignment.getScreeningId())) {
                throw BusinessException.getException("Staff member is already assigned to this screening!");
            }
        }
        // Check if the staff member is already assigned to another screening at the same time
        Screening newScreening = screening;
        for (StaffAssignment assignment : staffAssignmentRepository.findAll()) {
            if (!assignment.getId().equals(staffAssignment.getId())
                    && assignment.getStaffId().equals(staffAssignment.getStaffId())) {
                Screening existingScreening = screeningRepository.findById(assignment.getScreeningId());
                if (existingScreening.getDate().equals(newScreening.getDate())) {
                    throw BusinessException.getException("Staff member is already assigned to another screening at the same time!");
                }
            }
        }
    }

    public void saveStaff(Staff staff){
        staffValidation(staff);
        if (staff instanceof SupportStaff) {
            supportStaffRepository.save((SupportStaff) staff);
        } else if (staff instanceof TechnicalOperator) {
            technicalOperatorRepository.save((TechnicalOperator) staff);
        }
    }

    public void updateStaff(Staff staff){
        staffValidation(staff);
        if (staff.getId() == null || staff.getId().trim().isEmpty()) {
            throw BusinessException.getException("Cannot update staff without a valid id!");
        }
        if (staff instanceof SupportStaff) {
            if (supportStaffRepository.findById(staff.getId()) == null) {
                throw BusinessException.getException("Support Staff with id " + staff.getId() + " does not exist!");
            }
        } else if (staff instanceof TechnicalOperator) {
            if (technicalOperatorRepository.findById(staff.getId()) == null) {
                throw BusinessException.getException("Technical Operator with id " + staff.getId() + " does not exist!");
            }
        }
        if (staff instanceof SupportStaff) {
            supportStaffRepository.update((SupportStaff) staff);
        } else if (staff instanceof TechnicalOperator) {
            technicalOperatorRepository.update((TechnicalOperator) staff);
        }
    }

    public Staff findStaffById(String staffId){
        Staff staff = supportStaffRepository.findById(staffId);
        if (staff != null){
            return staff;
        }
        staff = technicalOperatorRepository.findById(staffId);
        if (staff == null){
            throw BusinessException.getException("Staff member with id " + staffId + " not found!");
        }
        return staff;
    }

    public List<Staff> findAllSupportStaff(){
        return new ArrayList<>(supportStaffRepository.findAll());
    }
    public List<Staff> findAllTechnicalOperators(){
        return new ArrayList<>(technicalOperatorRepository.findAll());
    }

    public List<Staff>findAllStaff(){
        List<Staff> allStaff = new ArrayList<>();
        allStaff.addAll(findAllSupportStaff());
        allStaff.addAll(findAllTechnicalOperators());
        return allStaff;
    }
    public void deleteStaff(String staffId){
        Staff staff = findStaffById(staffId);
        List<String> assignmentIds = new ArrayList<>();
        for(StaffAssignment assignment : staffAssignmentRepository.findAll()){
            if(assignment.getStaffId().equals(staffId)){
                assignmentIds.add(assignment.getId());
            }
        }
        for(String assignmentId : assignmentIds){
            staffAssignmentRepository.delete(assignmentId);
        }
        if (staff instanceof SupportStaff){
            supportStaffRepository.delete(staffId);
        }
        else if (staff instanceof TechnicalOperator)
        {
            technicalOperatorRepository.delete(staffId);
        }
    }

    public void saveStaffAssignment(StaffAssignment staffAssignment){
        staffAssignmentValidation(staffAssignment);
        staffAssignmentRepository.save(staffAssignment);
    }

    public void updateStaffAssignment(StaffAssignment staffAssignment){
        staffAssignmentValidation(staffAssignment);
        staffAssignmentRepository.update(staffAssignment);
    }

    public void deleteStaffAssignment(String staffAssignmentId){
        if (staffAssignmentRepository.findById(staffAssignmentId) == null){
            throw BusinessException.getException("Staff Assignment doesn't exist!");
        }
        staffAssignmentRepository.delete(staffAssignmentId);
    }

    public StaffAssignment findStaffAssignmentById(String id){
        if (staffAssignmentRepository.findById(id) == null){
            throw BusinessException.getException("Assignment with " + id + " not found!");
        }
        return staffAssignmentRepository.findById(id);
    }

    public List<StaffAssignment> findAllStaffAssignments(){
        return staffAssignmentRepository.findAll();
    }
    // Find all staff members assigned to a specific screening
    public List<Staff> findStaffForScreening(String screeningId){
        List<Staff> assignedStaff = new ArrayList<>();
        for (StaffAssignment assignment: staffAssignmentRepository.findAll()){
            if (!screeningId.equals(assignment.getScreeningId())) continue;
            Staff staff = findStaffById(assignment.getStaffId());
            assignedStaff.add(staff);
        }
        return assignedStaff;
    }

    public List<StaffAssignment> findStaffAssignmentsForScreening(String screeningId){
        List<StaffAssignment> result = new ArrayList<>();
        for (StaffAssignment assignment : staffAssignmentRepository.findAll()){
            if (screeningId.equals(assignment.getScreeningId())){
                result.add(assignment);
            }
        }
        return result;
    }





    public List<SupportStaff> findSupportStaffSorted(String sortBy, boolean ascending) {
        return SortUtils.sortEntities(supportStaffRepository.findAll(), sortBy, ascending ? "asc" : "desc", supportStaffComparators);
    }

    public List<TechnicalOperator> findTechnicalOperatorsSorted(String sortBy, boolean ascending) {
        return SortUtils.sortEntities(technicalOperatorRepository.findAll(), sortBy, ascending ? "asc" : "desc", technicalOperatorComparators);
    }

    private Predicate<SupportStaff> getSupportStaffFilterPredicate(String name, Role role) {
        List<Predicate<SupportStaff>> predicates = new ArrayList<>();
        FilterUtils.addContainsIgnoreCase(predicates, SupportStaff::getName, name);
        FilterUtils.addEqualsFilter(predicates, SupportStaff::getRole, role);
        return FilterUtils.combinePredicates(predicates);
    }

    public List<SupportStaff> findFilteredSupportStaff(String name, Role role) {
        return supportStaffRepository.findAll().stream()
                .filter(getSupportStaffFilterPredicate(name, role))
                .toList();
    }

    public List<SupportStaff> findFilteredSortedSupportStaff(
            String name, Role role, String sortBy, boolean ascending
    ) {
        return SortUtils.sortEntities(
                findFilteredSupportStaff(name, role),
                sortBy,
                ascending ? "asc" : "desc",
                supportStaffComparators
        );
    }

    private Predicate<TechnicalOperator> getTechnicalOperatorFilterPredicate(
            String name, Specialization specialization
    ) {
        List<Predicate<TechnicalOperator>> predicates = new ArrayList<>();
        FilterUtils.addContainsIgnoreCase(predicates, TechnicalOperator::getName, name);
        FilterUtils.addEqualsFilter(predicates, TechnicalOperator::getSpecialization, specialization);
        return FilterUtils.combinePredicates(predicates);
    }

    public List<TechnicalOperator> findFilteredTechnicalOperators(
            String name, Specialization specialization
    ) {
        return technicalOperatorRepository.findAll().stream()
                .filter(getTechnicalOperatorFilterPredicate(name, specialization))
                .toList();
    }

    public List<TechnicalOperator> findFilteredSortedTechnicalOperators(
            String name, Specialization specialization, String sortBy, boolean ascending
    ) {
        return SortUtils.sortEntities(
                findFilteredTechnicalOperators(name, specialization),
                sortBy,
                ascending ? "asc" : "desc",
                technicalOperatorComparators
        );
    }

    public List<StaffAssignment> findStaffAssignmentsSorted(String sortBy, boolean ascending) {
        return SortUtils.sortEntities(findAllStaffAssignments(), sortBy, ascending ? "asc" : "desc", staffAssignmentComparators);
    }

    private Predicate<StaffAssignment> getStaffAssignmentFilterPredicate(
            String hallId,
            LocalDate screeningDate,
            LocalTime screeningTime,
            String staffName
    ) {
        List<Predicate<StaffAssignment>> predicates = new ArrayList<>();
        FilterUtils.addEqualsFilter(predicates, this::getAssignmentHallId, hallId);
        FilterUtils.addEqualsFilter(predicates, this::getAssignmentScreeningLocalDate, screeningDate);
        FilterUtils.addEqualsFilter(
                predicates,
                this::getAssignmentScreeningLocalTime,
                screeningTime == null ? null : screeningTime.truncatedTo(ChronoUnit.MINUTES)
        );
        FilterUtils.addContainsIgnoreCase(predicates, this::getAssignmentStaffName, staffName);
        return FilterUtils.combinePredicates(predicates);
    }

    public List<StaffAssignment> findFilteredStaffAssignments(
            String hallId,
            LocalDate screeningDate,
            LocalTime screeningTime,
            String staffName
    ) {
        return findAllStaffAssignments().stream()
                .filter(getStaffAssignmentFilterPredicate(hallId, screeningDate, screeningTime, staffName))
                .toList();
    }

    public List<StaffAssignment> findFilteredSortedStaffAssignments(
            String hallId,
            LocalDate screeningDate,
            LocalTime screeningTime,
            String staffName,
            String sortBy,
            boolean ascending
    ) {
        return SortUtils.sortEntities(
                findFilteredStaffAssignments(hallId, screeningDate, screeningTime, staffName),
                sortBy,
                ascending ? "asc" : "desc",
                staffAssignmentComparators
        );
    }

}