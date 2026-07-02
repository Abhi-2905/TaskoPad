package com.example.Task_Management.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Task_Management.Entity.project;

@Repository
public interface ProjectRepository
                extends JpaRepository<project, Integer> {

}