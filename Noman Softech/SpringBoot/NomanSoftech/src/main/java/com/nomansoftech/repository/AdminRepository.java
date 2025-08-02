package com.nomansoftech.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nomansoftech.entities.Admin;

public interface AdminRepository extends JpaRepository<Admin, Integer>{

	Admin findAdminByEmail(String email);
	
	

}
