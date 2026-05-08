package de.tdd.productapi.service;

import de.tdd.productapi.dto.ProductDto;
import de.tdd.productapi.exception.ProductNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class ProductServiceTest {

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductServiceImpl();
    }

    @Test
    void findAll_whenEmpty_returnsEmptyList() {
        assertThat(service.findAll()).isEmpty();
    }

    @Test
    void create_assignsIdAndReturnsDto() {
        var dto = new ProductDto(null, "Bleistift", 0.50);

        var result = service.create(dto);

        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo("Bleistift");
        assertThat(result.price()).isEqualTo(0.50);
    }

    @Test
    void findAll_afterCreate_containsProduct() {
        service.create(new ProductDto(null, "Heft", 1.20));

        List<ProductDto> all = service.findAll();

        assertThat(all).hasSize(1);
        assertThat(all.get(0).name()).isEqualTo("Heft");
    }

    @Test
    void findById_whenExists_returnsProduct() {
        var created = service.create(new ProductDto(null, "Lineal", 2.99));

        var found = service.findById(created.id());

        assertThat(found).isEqualTo(created);
    }

    @Test
    void findById_whenNotFound_throwsProductNotFoundException() {
        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_multipleProducts_assignsDistinctIds() {
        var first = service.create(new ProductDto(null, "Stift", 1.50));
        var second = service.create(new ProductDto(null, "Heft", 0.80));

        assertThat(first.id()).isNotEqualTo(second.id());
    }
}
