package com.example.demo.service;

import com.example.demo.model.Department;
import org.springframework.data.domain.Page;
import java.util.List;

public interface DepartmentService {



    Department addDepartment(Department department);




    Page<Department> getAllDepartments(int page, int size);


    Department getDepartmentById(Long id);

    Department updateDepartment(Long id, Department department);

    void deleteDepartment(Long id);
}
