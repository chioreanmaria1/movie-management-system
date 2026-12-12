package com.example.moviemanagement.service;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StaffService {
    public final BaseRepository<SupportStaff> supportStaffRepository;
    public final BaseRepository<TechnicalOperator> technicalOperatorRepository;
    public final BaseRepository<StaffAssignment> staffAssignmentRepository;
    public final BaseRepository<Screening> screeningRepository;
    public final BaseRepository<Hall> hallRepository;

    public StaffService(BaseRepository<SupportStaff> supportStaffRepository, BaseRepository<TechnicalOperator> technicalOperatorRepository, BaseRepository<StaffAssignment> staffAssignmentRepository, BaseRepository<Screening> screeningRepository, BaseRepository<Hall> hallRepository) {
        this.supportStaffRepository = supportStaffRepository;
        this.technicalOperatorRepository = technicalOperatorRepository;
        this.staffAssignmentRepository = staffAssignmentRepository;
        this.screeningRepository = screeningRepository;
        this.hallRepository = hallRepository;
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
            if (assignment.getStaffId().equals(staffAssignment.getStaffId()) && assignment.getScreeningId().equals(staffAssignment.getScreeningId())) {
                throw BusinessException.getException("Staff member is already assigned to this screening!");
            }
        }
        // Check if the staff member is already assigned to another screening at the same time
        Screening newScreening = screening;
        for (StaffAssignment assignment : staffAssignmentRepository.findAll()) {
            if (assignment.getStaffId().equals(staffAssignment.getStaffId())) {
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





    public List<StaffAssignment> findStaffAssignmentsSorted(String sortby, boolean ascending) {
        List<StaffAssignment> assignments = staffAssignmentRepository.findAll();
        Comparator<StaffAssignment> comparator;

        switch (sortby) {
            case "hallName":
                comparator = (a1, a2) -> String.CASE_INSENSITIVE_ORDER.compare(
                        hallRepository.findById(screeningRepository.findById(a1.getScreeningId()).getHallId()).getName(),
                        hallRepository.findById(screeningRepository.findById(a2.getScreeningId()).getHallId()).getName()
                );
                break;
            case "screeningDate":
                comparator = (a1, a2) -> screeningRepository.findById(a1.getScreeningId()).getDate().compareTo(
                        screeningRepository.findById(a2.getScreeningId()).getDate()
                );
                break;
            default:
                throw BusinessException.getException("Invalid sortBy parameter: " + sortby);
        }

        if (ascending) {
            return assignments.stream().sorted(comparator).collect(Collectors.toList());
        } else {
            return assignments.stream().sorted(comparator.reversed()).collect(Collectors.toList());
        }
    }

    public List<SupportStaff> findSupportStaffSorted(String sortBy, boolean ascending) {
        List<SupportStaff> supportStaffList = supportStaffRepository.findAll();
        Comparator<SupportStaff> comparator;

        switch (sortBy) {
            case "name":
                comparator = (s1,s2) -> String.CASE_INSENSITIVE_ORDER.compare(s1.getName(), s2.getName());
                break;
            case "role":
                comparator = (s1,s2) -> String.CASE_INSENSITIVE_ORDER.compare(s1.getRole().toString(), s2.getRole().toString());
                break;
            default:
                throw BusinessException.getException("Invalid sortBy parameter: " + sortBy);
        }

        if (ascending) {
            return supportStaffList.stream().sorted(comparator).collect(Collectors.toList());
        } else {
            return supportStaffList.stream().sorted(comparator.reversed()).collect(Collectors.toList());
        }
    }

    public List<TechnicalOperator> findTechnicalOperatorsSorted(String sortBy, boolean ascending) {
        List<TechnicalOperator> technicalOperators = technicalOperatorRepository.findAll();
        Comparator<TechnicalOperator> comparator;

        switch (sortBy) {
            case "name":
                comparator = (t1, t2) -> String.CASE_INSENSITIVE_ORDER.compare(t1.getName(), t2.getName());
                break;
            case "specialization":
                comparator = (t1, t2) -> String.CASE_INSENSITIVE_ORDER.compare(t1.getSpecialization().toString(), t2.getSpecialization().toString());
                break;
            default:
                throw BusinessException.getException("Invalid sortBy parameter: " + sortBy);
        }

        if (ascending) {
            return technicalOperators.stream().sorted(comparator).collect(Collectors.toList());
        } else {
            return technicalOperators.stream().sorted(comparator.reversed()).collect(Collectors.toList());
        }
    }

}