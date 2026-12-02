package com.example.demo.controller;

import com.example.demo.model.Department;
import com.example.demo.service.DepartmentService;
import org.springframework.web.bind.annotation.*;
import com.example.demo.response.ApiResponse;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }


    /**
     *
     * @param department Department
     *
     */
    @PostMapping
    public ApiResponse<Department> addDepartment(@RequestBody Department department) {
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Department name cannot be empty");

        }

        Department saved = departmentService.addDepartment(department);
        return ApiResponse.success(saved);
    }



    /**
     *
     * @param page page index
     * @param size page size
     *
     */
    @GetMapping
    public ApiResponse<Page<Department>> getAllDepartments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Department> departments = departmentService.getAllDepartments(page, size);
        return ApiResponse.success(departments);
    }

    /**
     *
     * @param id get department by id
     *
     */
    @GetMapping("/{id}")
    public ApiResponse<Department> getDepartmentById(@PathVariable Long id) {
        Department department = departmentService.getDepartmentById(id);
        if (department == null) {
            throw new IllegalArgumentException("Department not found with ID: " + id);
        }
        return ApiResponse.success(department);
    }

    /**
     *
     * @param id used to update
     * @param department used to update
     *
     */
    @PutMapping("/{id}")
    public ApiResponse<Department> updateDepartment(@PathVariable Long id, @RequestBody Department department) {

        Department updated = departmentService.updateDepartment(id, department);
        return ApiResponse.success(updated);
    }

    /**
     *
     * @param id delete by id
     *
     */
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ApiResponse.success("Department deleted successfully");
    }



}


