package com.restAPI.departmentAPI;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentRepository dpr;

    @Override
    public Department saveDepartment(Department department) throws Exception {
        int retryCount = 3;
        for (int i = 0; i < retryCount; i++) {
            try {
                return dpr.save(department);
            } catch (ObjectOptimisticLockingFailureException e) {
                if (i == retryCount - 1) {
                    throw new Exception("Conflict occurred while saving the department", e);
                }
                // Optional: add a delay before retrying
                // Thread.sleep(1000);
            }
        }
        return null; // Should never reach here
    }

    @Override
    public List<Department> fetchDepartmentList() {
        return (List<Department>) dpr.findAll();
    }

    @Override
    public Department updateDepartment(Department department, Long departmentId) {
        Department depDB = dpr.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found with id: " + departmentId));

        if (Objects.nonNull(department.getDepartmentName())
                && !department.getDepartmentName().isBlank()) {
            depDB.setDepartmentName(department.getDepartmentName());
        }

        if (Objects.nonNull(department.getDepartmentAddress())
                && !department.getDepartmentAddress().isBlank()) {
            depDB.setDepartmentAddress(department.getDepartmentAddress());
        }

        if (Objects.nonNull(department.getDepartmentCode())
                && !department.getDepartmentCode().isBlank()) {
            depDB.setDepartmentCode(department.getDepartmentCode());
        }

        return dpr.save(depDB);
    }

    @Override
    public void deleteDepartmentById(Long departmentId) {
        dpr.deleteById(departmentId);
    }
