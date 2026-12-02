package com.example.demo.repository;

import com.example.demo.model.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long>{


    Page<Department> findByDelStatus(Integer delStatus, Pageable pageable);

}
