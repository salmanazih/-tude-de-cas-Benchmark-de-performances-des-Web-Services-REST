package com.oussama.bench.vd.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oussama.bench.vd.domain.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}