package com.oussama.bench.vc.repo;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.oussama.bench.vc.domain.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {

    Page<Item> findByCategoryId(Long categoryId, Pageable pageable);

    List<Item> findByCategoryId(Long categoryId);

    /**
     * Join fetch variant: avoids the N+1 selects on the lazy category when the
     * payload includes it. Measured against findByCategoryId in the benchmark.
     */
    @Query(value = "select i from Item i join fetch i.category where i.category.id = :cid",
           countQuery = "select count(i) from Item i where i.category.id = :cid")
    Page<Item> findByCategoryIdJoinFetch(@Param("cid") Long categoryId, Pageable pageable);
}