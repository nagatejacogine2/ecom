package com.ecom.service.impl;

import com.ecom.exceptions.ResourceNotFoundException;
import com.ecom.model.Category;
import com.ecom.model.Product;
import com.ecom.payload.ProductDTO;
import com.ecom.payload.ProductResponse;
import com.ecom.repositories.CategoryRepository;
import com.ecom.repositories.ProductRepository;
import com.ecom.service.FileService;
import com.ecom.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;
    private final FileService fileService;
    @Override
    public ProductDTO addProduct(Product product, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","categoryId",String.valueOf(categoryId)));
        product.setCategory(category);
        product.setSpecialPrice(calculateDiscount(product.getPrice(), product.getDiscount()));
        Product savedProduct = productRepository.save(product);
        return modelMapper.map(savedProduct, ProductDTO.class);
    }

    @Override
    public ProductResponse getAllProducts() {
        List<Product> products = productRepository.findAll();
        List<ProductDTO> productDto = products.stream()
                .map(p -> modelMapper.map(p, ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDto);
        return productResponse;
    }

    @Override
    public ProductResponse searchByCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","categoryId",String.valueOf(categoryId)));
        List<Product> products = productRepository.findByCategory(category);
        List<ProductDTO> savedProducts = products.stream()
                .map(p -> modelMapper.map(p, ProductDTO.class)).toList();
        return new ProductResponse(savedProducts);
    }

    @Override
    public ProductResponse searchProductByKeyword(String keyword) {
        List<Product> savedProducts = productRepository.findByProductNameLikeIgnoreCase('%'+keyword+'%');
        List<ProductDTO> productDtos = savedProducts.stream()
                .map(p -> modelMapper.map(p, ProductDTO.class)).toList();
        return new ProductResponse(productDtos);
    }

    @Override
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","productId", String.valueOf(productId)));
        existingProduct.setProductName(productDTO.getProductName());
        existingProduct.setPrice(productDTO.getPrice());
        existingProduct.setDiscount(productDTO.getDiscount());
        existingProduct.setSpecialPrice(calculateDiscount(productDTO.getPrice(), productDTO.getDiscount()));
        existingProduct.setQuantity(productDTO.getQuantity());
        Product updateProduct = productRepository.save(existingProduct);
        return modelMapper.map(updateProduct, ProductDTO.class);
    }

    @Override
    public String deleteProdcutById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","productId", String.valueOf(productId)));
        productRepository.delete(product);
        return "Product has been deleted";
    }

    @Override
    public String updateProductImage(Long productId, MultipartFile file) {
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","productId", String.valueOf(productId)));
        String path = "images/";
        String fileName = fileService.uploadImage(path, file);
        existingProduct.setImage(fileName);
        productRepository.save(existingProduct);
        return "Image has been updated";
    }

    private BigDecimal calculateDiscount(BigDecimal price, BigDecimal discount) {
        return price.
                subtract(price.multiply(discount)
                        .divide(new BigDecimal(100),2));

    }
}
