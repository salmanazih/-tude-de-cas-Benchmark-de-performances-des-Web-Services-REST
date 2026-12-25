package com.oussama.bench.vc.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oussama.bench.vc.domain.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}