package de.tdd.productapi.service;

import de.tdd.productapi.dto.ProductDto;
import de.tdd.productapi.exception.ProductNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductServiceImpl implements ProductService {

    private final List<ProductDto> products = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public List<ProductDto> findAll() {
        return List.copyOf(products);
    }

    @Override
    public ProductDto findById(Long id) {
        return products.stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    public ProductDto create(ProductDto dto) {
        ProductDto saved = new ProductDto(idCounter.getAndIncrement(), dto.name(), dto.price());
        products.add(saved);
        return saved;
    }
}
