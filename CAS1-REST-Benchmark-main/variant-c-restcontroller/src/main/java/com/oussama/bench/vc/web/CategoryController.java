package com.oussama.bench.vc.web;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.oussama.bench.vc.domain.Category;
import com.oussama.bench.vc.domain.Item;
import com.oussama.bench.vc.dto.ItemDto;
import com.oussama.bench.vc.repo.CategoryRepository;
import com.oussama.bench.vc.repo.ItemRepository;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryRepository categories;
    private final ItemRepository items;

    public CategoryController(CategoryRepository categories, ItemRepository items) {
        this.categories = categories;
        this.items = items;
    }

    @GetMapping
    public Page<Category> list(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size) {
        return categories.findAll(PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public Category get(@PathVariable Long id) {
        return categories.findById(id).orElseThrow(() -> new NotFound("Category " + id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Category create(@RequestBody Category body) {
        body.setId(null);
        body.setUpdatedAt(Instant.now());
        return categories.save(body);
    }

    @PutMapping("/{id}")
    public Category update(@PathVariable Long id, @RequestBody Category body) {
        Category existing = categories.findById(id).orElseThrow(() -> new NotFound("Category " + id));
        existing.setCode(body.getCode());
        existing.setName(body.getName());
        existing.setUpdatedAt(Instant.now());
        return categories.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        categories.deleteById(id);
    }

    /** Reverse association, paginated to keep the payload bounded. */
    @GetMapping("/{id}/items")
    public List<ItemDto> items(@PathVariable Long id,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "50") int size) {
        return items.findByCategoryId(id, PageRequest.of(page, size)).stream()
                .map(i -> new ItemDto(i.getId(), i.getSku(), i.getName(), i.getPrice(),
                        i.getStock(), i.getCategory().getId(), i.getDescription()))
                .toList();
    }
}