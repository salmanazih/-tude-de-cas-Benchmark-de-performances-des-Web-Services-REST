package com.oussama.bench.vd.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 32)
    private String code;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    // Excluded from JSON to avoid loading every item when serializing a category
    @JsonIgnore
    @OneToMany(mappedBy = "category")
    private List<Item> items = new ArrayList<>();
    /**
     * Spring Data REST serializes the association as a URI (for example
     * "http://localhost:8092/categories/5"). This creator rebuilds the
     * reference from the trailing id so a POST stays valid.
     */
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public Category(String uriOrId) {
        if (uriOrId != null && !uriOrId.isBlank()) {
            String[] parts = uriOrId.split("/");
            try {
                this.id = Long.parseLong(parts[parts.length - 1]);
            } catch (NumberFormatException ignored) {
                this.id = null;
            }
        }
    }

    public Category() {
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }
}