package com.freshgo.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.freshgo.dto.ProductBundleDTO;
import com.freshgo.dto.ProductDTO;
import com.freshgo.dto.ShoppingCartDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainFieldAliasTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void acceptsLegacyProductAndBundleFieldsButSerializesFreshGoNames() throws Exception {
        ProductDTO product = objectMapper.readValue(
                "{\"flavors\":[{\"dishId\":7,\"name\":\"Size\",\"value\":\"[\\\"Single\\\"]\"}]}",
                ProductDTO.class
        );
        ProductBundleDTO bundle = objectMapper.readValue(
                "{\"setmealDishes\":[{\"setmealId\":8,\"dishId\":7,\"name\":\"Product\"}]}",
                ProductBundleDTO.class
        );
        ShoppingCartDTO cart = objectMapper.readValue(
                "{\"dishId\":7,\"setmealId\":8,\"dishFlavor\":\"Size:Single\"}",
                ShoppingCartDTO.class
        );

        assertEquals(7L, product.getSpecifications().get(0).getProductId());
        assertEquals(8L, bundle.getItems().get(0).getProductBundleId());
        assertEquals(7L, bundle.getItems().get(0).getProductId());
        assertEquals(7L, cart.getProductId());
        assertEquals(8L, cart.getProductBundleId());
        assertEquals("Size:Single", cart.getProductSpecification());

        String productJson = objectMapper.writeValueAsString(product);
        String bundleJson = objectMapper.writeValueAsString(bundle);
        String cartJson = objectMapper.writeValueAsString(cart);

        assertTrue(productJson.contains("\"specifications\""));
        assertTrue(bundleJson.contains("\"items\""));
        assertTrue(cartJson.contains("\"productSpecification\""));
        assertFalse(productJson.contains("\"flavors\""));
        assertFalse(bundleJson.contains("\"setmealDishes\""));
        assertFalse(cartJson.contains("\"dishFlavor\""));
    }
}
