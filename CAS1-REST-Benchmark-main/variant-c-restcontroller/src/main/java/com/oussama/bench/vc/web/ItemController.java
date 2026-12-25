package com.oussama.bench.vc.web;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
@RequestMapping("/items")
public class ItemController {

    private final ItemRepository items;
    private final CategoryRepository categories;

    public ItemController(ItemRepository items, CategoryRepository categories) {
        this.items = items;
        this.categories = categories;
    }

    /**
     * Returns a Page of flat DTOs. Returning the entity directly fails because
     * the lazy Category proxy cannot be serialized outside a session.
     */
    @GetMapping
    public Page<ItemDto> list(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "50") int size,
                              @RequestParam(required = false) Long categoryId,
                              @RequestParam(defaultValue = "false") boolean joinFetch) {
        PageRequest request = PageRequest.of(page, size, Sort.by("id"));
        Page<Item> result;
        if (categoryId != null) {
            // joinFetch=true is the anti N+1 variant of the same query
            result = joinFetch
                    ? items.findByCategoryIdJoinFetch(categoryId, request)
                    : items.findByCategoryId(categoryId, request);
        } else {
            result = items.findAll(request);
        }
        return result.map(this::toDto);
    }

    @GetMapping("/{id}")
    public ItemDto get(@PathVariable Long id) {
        return toDto(items.findById(id).orElseThrow(() -> new NotFound("Item " + id)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemDto create(@RequestBody ItemDto body) {
        Item item = new Item();
        item.setSku(body.sku());
        item.setName(body.name());
        item.setPrice(body.price() == null ? BigDecimal.ZERO : body.price());
        item.setStock(body.stock());
        item.setDescription(body.description());
        item.setUpdatedAt(Instant.now());
        item.setCategory(resolveCategory(body.categoryId()));
        return toDto(items.save(item));
    }

    @PutMapping("/{id}")
    public ItemDto update(@PathVariable Long id, @RequestBody ItemDto body) {
        Item item = items.findById(id).orElseThrow(() -> new NotFound("Item " + id));
        item.setSku(body.sku());
        item.setName(body.name());
        if (body.price() != null) {
            item.setPrice(body.price());
        }
        item.setStock(body.stock());
        item.setDescription(body.description());
        item.setUpdatedAt(Instant.now());
        if (body.categoryId() != null) {
            item.setCategory(resolveCategory(body.categoryId()));
        }
        return toDto(items.save(item));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        items.deleteById(id);
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) {
            throw new NotFound("Category");
        }
        return categories.findById(categoryId).orElseThrow(() -> new NotFound("Category " + categoryId));
    }

    private ItemDto toDto(Item item) {
        return new ItemDto(item.getId(), item.getSku(), item.getName(), item.getPrice(),
                item.getStock(), item.getCategory().getId(), item.getDescription());
    }
}