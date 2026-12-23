package com.version1.pat.lookups.products;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.user.authorization.ExcludeFromAuthorisationCheck;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/lookups/products")
@Slf4j
public class ProductsController {

    private ProductsService service;

    @Autowired
    public ProductsController(ProductsService service) {
        this.service = service;
    }

    @GetMapping
    @ExcludeFromAuthorisationCheck
    public ResponseEntity getProducts(@RequestParam String category, @RequestParam(required = false) boolean detailed) {
        try {
            log.info("Entered getProducts for category " + category + ". detailed = " + detailed);
            if (detailed)
                return new ResponseEntity(service.getProductList(ProductCategory.valueOf(category)), HttpStatus.OK);
            else
                return new ResponseEntity(service.getProductList(ProductCategory.valueOf(category)).stream().map(product -> Map.of("name", product.getName(), "code", product.getCode())).collect(Collectors.toList()), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception in getProducts(): " + e.getMessage(), e);
            throw new ApiException("Exception in getProducts(): " + e.getMessage());
        }
    }

    @GetMapping("/{code}")
    @ExcludeFromAuthorisationCheck
    public ResponseEntity getProduct(@PathVariable String code) {
        try {
            log.info("Entered getProduct with code " + code);
            Optional<Product> matchingProduct = service.getAllProducts().stream().filter(product -> product.getCode().equals(code)).findFirst();
            if (matchingProduct.isEmpty())
                return ResponseEntity.notFound().build();
            else
                return new ResponseEntity(matchingProduct.get(), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception in getProduct(): " + e.getMessage(), e);
            throw new ApiException("Exception in getProduct(): " + e.getMessage());
        }
    }

    @GetMapping("/search")
    @ExcludeFromAuthorisationCheck
    public ResponseEntity fuzzySearch(@RequestParam String category, @RequestParam String productName, @RequestParam(required = false) String productVersion) {
        try {
            log.info("Entered fuzzySearch for product " + productName + " and version " + productVersion);
            Optional<MatchedProduct> matchingOS = service.fuzzySearch(ProductCategory.valueOf(category), productName, productVersion);
            if (matchingOS.isEmpty())
                return ResponseEntity.notFound().build();
            else
                return new ResponseEntity(matchingOS.get(), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception in fuzzySearch(): " + e.getMessage(), e);
            throw new ApiException("Exception in fuzzySearch(): " + e.getMessage());
        }
    }
}
