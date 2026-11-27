package com.eFinanceGroup10.eFinance.repository;

import com.eFinanceGroup10.eFinance.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** Categories a user may use: active global (predefined) ones plus the user's own. */
    @Query("SELECT c FROM Category c WHERE (c.owner IS NULL AND c.predefined = true) OR c.owner.id = :userId")
    List<Category> findAvailableToUser(@Param("userId") Long userId);

    /** A category with the given name that the user may use (own or active global). */
    @Query("SELECT c FROM Category c WHERE c.name = :name AND ((c.owner IS NULL AND c.predefined = true) OR c.owner.id = :userId)")
    List<Category> findAvailableByName(@Param("name") String name, @Param("userId") Long userId);

    @Query("SELECT c FROM Category c WHERE c.owner IS NULL AND c.name = :name")
    List<Category> findGlobalByName(@Param("name") String name);
}
