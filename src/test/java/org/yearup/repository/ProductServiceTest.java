package org.yearup.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.product.Product;
import org.yearup.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product(int id, String name, String price, int categoryId, String subCategory) {
        return product(id, name, price, categoryId, subCategory, false);
    }

    private Product product(int id, String name, String price, int categoryId, String subCategory, boolean featured) {
        return new Product(id, name, new BigDecimal(price), categoryId, "", subCategory, 0, featured, "");
    }

    private Product existingProduct() {
        Product existing = product(1, "The Beatles - Abbey Road Vinyl", "29.99", 1, "Rock", true);
        existing.setDescription("Classic Beatles album remastered on 180-gram vinyl.");
        existing.setStock(7);
        existing.setImageUrl("abbey-road-vinyl.jpg");
        return existing;
    }

    private Product validUpdate(int id) {
        Product updated = product(id, "Led Zeppelin IV Vinyl", "234.56", 2, "Pop", false);
        updated.setDescription("Updated by the Insomnia tests");
        updated.setStock(42);
        updated.setImageUrl("updated.jpg");
        return updated;
    }

    @Test
    void search_returnsAllProducts_whenNoFiltersAreGiven() {
        Product p1 = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, "Jazz");
        Product p2 = product(2, "The Beatles - Abbey Road Vinyl", "19.00", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Product> result = productService.search(null, null, null, null);

        assertEquals(List.of(p1, p2), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_usesFindByCategoryId_whenCategoryIdIsGiven() {
        Product p1 = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, "Jazz");
        Product p2 = product(2, "Fleetwood Mac - Rumours Vinyl", "19.00", 2, "Rock");
        when(productRepository.findByCategoryId(1)).thenReturn(List.of(p1));

        List<Product> result = productService.search(1, null, null, null);

        assertEquals(List.of(p1), result);
        verify(productRepository).findByCategoryId(1);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_returnsEmptyList_whenRepositoryHasNoProducts() {
        when(productRepository.findAll()).thenReturn(List.of());

        List<Product> result = productService.search(null, null, null, null);

        assertTrue(result.isEmpty());
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_returnsEmptyList_whenCategoryHasNoProducts() {
        when(productRepository.findByCategoryId(99)).thenReturn(List.of());

        List<Product> result = productService.search(99, null, null, null);

        assertTrue(result.isEmpty());
        verify(productRepository).findByCategoryId(99);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_withCategoryIdZero_usesFindByCategoryIdNotFindAll() {
        Product p1 = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 0, "Jazz");
        when(productRepository.findByCategoryId(0)).thenReturn(List.of(p1));

        List<Product> result = productService.search(0, null, null, null);

        assertEquals(List.of(p1), result);
        verify(productRepository).findByCategoryId(0);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_minPriceOnly_excludesCheaperProducts_butIncludesEqualPrice() {
        Product below = product(1, "The Beatles - Abbey Road Vinyl", "10.00", 1, "Rock");
        Product equal = product(2, "Led Zeppelin IV Vinyl", "18.00", 1, "Rock");
        Product above = product(3, "Queen - A Night at the Opera Vinyl", "25.00", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(below, equal, above));

        List<Product> result = productService.search(null, new BigDecimal("18.00"), null, null);

        assertEquals(List.of(equal, above), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_maxPriceOnly_excludesPricierProducts_butIncludesEqualPrice() {
        Product below = product(1, "The Beatles - Abbey Road Vinyl", "10.00", 1, "Rock");
        Product equal = product(2, "Led Zeppelin IV Vinyl", "18.00", 1, "Rock");
        Product above = product(3, "Queen - A Night at the Opera Vinyl", "25.00", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(below, equal, above));

        List<Product> result = productService.search(null, null, new BigDecimal("18.00"), null);

        assertEquals(List.of(below, equal), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_minAndMaxPrice_includesBothBoundaries() {
        Product below = product(1, "AC/DC - Back in Black CD", "10.00", 1, "Rock");
        Product atMin = product(2, "The Cars - Cars CD", "18.00", 1, "Rock");
        Product inside = product(3, "U2 - The Joshua Tree CD", "19.00", 1, "Rock");
        Product atMax = product(4, "Metallica - Master of Puppets CD", "25.00", 1, "Rock");
        Product above = product(5, "Motörhead - Ace of Spades CD", "30.00", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(below, atMin, inside, atMax, above));

        List<Product> result = productService.search(null, new BigDecimal("18.00"), new BigDecimal("25.00"), null);

        assertEquals(List.of(atMin, inside, atMax), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_minEqualsMaxPrice_returnsOnlyExactPriceMatches() {
        Product below = product(1, "The Beatles - White Album CD", "17.99", 1, "Rock");
        Product equal = product(2, "Red Hot Chili Peppers - By the way CD", "18.00", 1, "Rock");
        Product above = product(3, "The Cars - Cars CD", "18.01", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(below, equal, above));

        List<Product> result = productService.search(null, new BigDecimal("18.00"), new BigDecimal("18.00"), null);

        assertEquals(List.of(equal), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_minPriceGreaterThanMaxPrice_returnsEmptyList() {
        Product p1 = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, "Jazz");
        Product p2 = product(2, "Fleetwood Mac - Rumours Vinyl", "19.00", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Product> result = productService.search(null, new BigDecimal("25.00"), new BigDecimal("18.00"), null);

        assertTrue(result.isEmpty());
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_minPrice_matchesRegardlessOfBigDecimalScale() {
        Product equal = product(1, "Led Zeppelin IV Vinyl", "18.00", 1, "Rock");
        Product below = product(2, "AC/DC - Back in Black CD", "17.99", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(equal, below));

        List<Product> result = productService.search(null, new BigDecimal("18.0"), null, null);

        assertEquals(List.of(equal), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_subCategory_matchesExactly() {
        Product jazz = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, "Jazz");
        Product rock = product(2, "Fleetwood Mac - Rumours Vinyl", "19.00", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(jazz, rock));

        List<Product> result = productService.search(null, null, null, "Jazz");

        assertEquals(List.of(jazz), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_subCategory_matchesCaseInsensitively() {
        Product jazz = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, "Jazz");
        Product jazzUpper = product(2, "Miles Davis - Kind of Blue CD", "20.00", 1, "JAZZ");
        Product rock = product(3, "Fleetwood Mac - Rumours Vinyl", "19.00", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(jazz, jazzUpper, rock));

        List<Product> result = productService.search(null, null, null, "jazz");

        assertEquals(List.of(jazz, jazzUpper), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_subCategory_returnsEmptyList_whenNoProductMatches() {
        Product p1 = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, "Jazz");
        Product p2 = product(2, "Fleetwood Mac - Rumours Vinyl", "19.00", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Product> result = productService.search(null, null, null, "Blues");

        assertTrue(result.isEmpty());
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_subCategory_excludesProductsWithNullSubCategory() {
        Product noSubCategory = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, null);
        Product jazz = product(2, "Miles Davis - Kind of Blue CD", "20.00", 1, "Jazz");
        when(productRepository.findAll()).thenReturn(List.of(noSubCategory, jazz));

        List<Product> result = productService.search(null, null, null, "Jazz");

        assertEquals(List.of(jazz), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_emptySubCategory_returnsEmptyList() {
        Product p1 = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, "Jazz");
        Product p2 = product(2, "Fleetwood Mac - Rumours Vinyl", "19.00", 1, "Rock");
        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Product> result = productService.search(null, null, null, "");

        assertTrue(result.isEmpty());
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_subCategoryWithSurroundingWhitespace_returnsEmptyList() {
        Product jazz = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, "Jazz");
        when(productRepository.findAll()).thenReturn(List.of(jazz));

        List<Product> result = productService.search(null, null, null, " Jazz ");

        assertTrue(result.isEmpty());
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_allFiltersCombined_appliesCategoryPriceAndSubCategory() {
        Product matchesAll = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, "Jazz");
        Product tooCheap = product(2, "Miles Davis - Kind of Blue CD", "10.00", 1, "Jazz");
        Product matchesAtMax = product(3, "Joni Mitchell - Hejira Vinyl", "25.00", 1, "Jazz");
        Product wrongSubCategory = product(4, "Fleetwood Mac - Rumours Vinyl", "20.00", 1, "Rock");
        when(productRepository.findByCategoryId(1)).thenReturn(List.of(matchesAll, tooCheap, matchesAtMax, wrongSubCategory));

        List<Product> result = productService.search(1, new BigDecimal("18.00"), new BigDecimal("25.00"), "jazz");

        assertEquals(List.of(matchesAll, matchesAtMax), result);
        verify(productRepository).findByCategoryId(1);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_combinedFilters_returnsEmptyList_whenAnyFilterExcludesAllProducts() {
        Product p1 = product(1, "Miles Davis - Kind of Blue Vinyl", "18.00", 1, "Jazz");
        Product p2 = product(2, "Miles Davis - Kind of Blue CD", "20.00", 1, "Jazz");
        when(productRepository.findByCategoryId(1)).thenReturn(List.of(p1, p2));

        List<Product> result = productService.search(1, null, null, "Rock");

        assertTrue(result.isEmpty());
        verify(productRepository).findByCategoryId(1);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void search_ignoresFeaturedStatus_whenFilteringByPriceAndSubCategory() {
        Product featured = product(1, "The Beatles - Abbey Road Vinyl", "18.00", 1, "Rock", true);
        Product nonFeatured = product(2, "Led Zeppelin IV Vinyl", "25.00", 1, "Rock", false);
        Product featuredButTooPricy = product(3, "Queen - A Night at the Opera Vinyl", "30.00", 1, "Rock", true);
        when(productRepository.findAll()).thenReturn(List.of(featured, nonFeatured, featuredButTooPricy));

        List<Product> result = productService.search(null, new BigDecimal("18.00"), new BigDecimal("25.00"), "Rock");

        assertEquals(List.of(featured, nonFeatured), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_copiesAllFieldsToExistingProductAndSaves() {
        Product existing = existingProduct();
        Product incoming = validUpdate(999);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        Product result = productService.update(1, incoming);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        Product saved = captor.getValue();
        assertSame(existing, saved);
        assertEquals(1, saved.getProductId());
        assertEquals("Led Zeppelin IV Vinyl", saved.getName());
        assertEquals(new BigDecimal("234.56"), saved.getPrice());
        assertEquals(2, saved.getCategoryId());
        assertEquals("Updated by the Insomnia tests", saved.getDescription());
        assertEquals("Pop", saved.getSubCategory());
        assertEquals(42, saved.getStock());
        assertFalse(saved.isFeatured());
        assertEquals("updated.jpg", saved.getImageUrl());
        assertEquals(existing, result);
        verify(productRepository).findById(1);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_allowsZeroStock() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setStock(0);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        Product result = productService.update(1, incoming);

        assertEquals(0, result.getStock());
        verify(productRepository).findById(1);
        verify(productRepository).save(existing);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenProductDoesNotExist() {
        when(productRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> productService.update(99, validUpdate(99)));

        verify(productRepository).findById(99);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenNameIsNull() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setName(null);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product name cannot be empty.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenNameIsBlank_andLeavesExistingUnchanged() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setName("   ");
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product name cannot be empty.", ex.getMessage());
        assertEquals("The Beatles - Abbey Road Vinyl", existing.getName());
        assertEquals(new BigDecimal("29.99"), existing.getPrice());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenPriceIsNull() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setPrice(null);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product price must be greater than 0.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenPriceIsZero() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setPrice(BigDecimal.ZERO);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product price must be greater than 0.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenCategoryIdIsZero() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setCategoryId(0);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product category id must be greater than 0.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenDescriptionIsNull() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setDescription(null);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product description cannot be empty.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenDescriptionIsBlank() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setDescription("   ");
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product description cannot be empty.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenSubCategoryIsNull() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setSubCategory(null);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product subcategory cannot be empty.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenSubCategoryIsBlank() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setSubCategory("   ");
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product subcategory cannot be empty.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenStockIsNegative() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setStock(-1);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product stock cannot be negative.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenImageUrlIsNull() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setImageUrl(null);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product imageUrl cannot be empty.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void update_throws_whenImageUrlIsBlank() {
        Product existing = existingProduct();
        Product incoming = validUpdate(1);
        incoming.setImageUrl("   ");
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, incoming));

        assertEquals("Product imageUrl cannot be empty.", ex.getMessage());
        verify(productRepository).findById(1);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }
}
