package com.restaurant.server.menu;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    @Query("select m from MenuItem m order by m.category.displayOrder, m.id")
    List<MenuItem> findAllOrdered();

    @Query("select m from MenuItem m where m.category.id = :categoryId order by m.id")
    List<MenuItem> findByCategory(@Param("categoryId") Long categoryId);
}
