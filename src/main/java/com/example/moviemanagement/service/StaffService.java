package com.example.moviemanagement.service;

import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StaffService {
    public final BaseRepository<SupportStaff> supportStaffRepository;
    public final BaseRepository<TechnicalOperator> technicalOperatorRepository;
    public final BaseRepository<StaffAssignment> staffAssignmentRepository;
    public final BaseRepository<Screening> screeningRepository;

    public StaffService(BaseRepository<SupportStaff> supportStaffRepository, BaseRepository<TechnicalOperator> technicalOperatorRepository, BaseRepository<StaffAssignment> staffAssignmentRepository, BaseRepository<Screening> screeningRepository) {
        this.supportStaffRepository = supportStaffRepository;
        this.technicalOperatorRepository = technicalOperatorRepository;
        this.staffAssignmentRepository = staffAssignmentRepository;
        this.screeningRepository = screeningRepository;
    }

    private void staffValidation(Staff staff){
        if (staff == null) {
            throw new IllegalArgumentException("Staff cannot be null!");
        }
        if (staff.getName() == null || staff.getName().trim().isEmpty()){
            throw new IllegalArgumentException("Staff must have a name!");
        }
        if (staff instanceof SupportStaff){
            if (((SupportStaff) staff).getRole() == null){
                throw new IllegalArgumentException("Support Staff must have a role!");
            }
            if (technicalOperatorRepository.findById(staff.getId()) != null) {
                throw new IllegalArgumentException("Id " + staff.getId() + " is already in use!");
            }
        }
        else if (staff instanceof TechnicalOperator){
            if (((TechnicalOperator) staff).getSpecialization() == null){
                throw new IllegalArgumentException("Technical Operator must have a specialization");
            }
            if (supportStaffRepository.findById(staff.getId()) != null){
                throw new IllegalArgumentException("Id " + staff.getId() + " is already in use!");
            }
        }
        else{
            throw new IllegalArgumentException("Staff must be either SupportStaff or TechnicalOperator!");
        }
    }

    private void staffAssignmentValidation(StaffAssignment staffAssignment) {
        Staff staff = findStaffById(staffAssignment.getStaffId());
        if (staff == null) {
            throw new IllegalArgumentException("Staff doesn't exist!");
        }
        if (screeningRepository.findById(staffAssignment.getScreeningId()) == null) {
            throw new IllegalArgumentException("Screening doesn't exist!!!");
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
            throw new IllegalArgumentException("Cannot update staff without a valid id!");
        }
        if (staff instanceof SupportStaff) {
            if (supportStaffRepository.findById(staff.getId()) == null) {
                throw new IllegalArgumentException("Support Staff with id " + staff.getId() + " does not exist!");
            }
        } else if (staff instanceof TechnicalOperator) {
            if (technicalOperatorRepository.findById(staff.getId()) == null) {
                throw new IllegalArgumentException("Technical Operator with id " + staff.getId() + " does not exist!");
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
            throw new IllegalArgumentException("Staff member with id " + staffId + " not found!");
        }
        return staff;
    }

    public List<Staff> findAllSupportStaff(){
        return new ArrayList<>(supportStaffRepository.findAll());
    }
    public List<Staff> findAllTechnicalOperator(){
        return new ArrayList<>(technicalOperatorRepository.findAll());
    }
    public List<Staff> findAllTechnicalOperators(){
        return findAllTechnicalOperator();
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
            throw new IllegalArgumentException("Staff Assignment doesn't exist!");
        }
        staffAssignmentRepository.delete(staffAssignmentId);
    }

    public StaffAssignment findStaffAssignmentById(String id){
        if (staffAssignmentRepository.findById(id) == null){
            throw new IllegalArgumentException("Assignment with " + id + "not found!");
        }
        return staffAssignmentRepository.findById(id);
    }

    public List<StaffAssignment> findAllStaffAssignments(){
        return staffAssignmentRepository.findAll();
    }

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

}