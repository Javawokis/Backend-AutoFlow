package com.javawokies.AutoFlow.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("api/v1/findAllProducts")
public class ProductoController {

    //TRATAMOS AL SERVICE COMO ATRIBUTO
    private final ProductService service;
    //INYECTAMOS DEPENDENCIAS
    @Autowired
    publico ProductoController(ProductsService service){
        this.service = service;
    };

    //METODO PARA CAMBIAR EL OBJETO A DTO ANTES DE HACER LA PETICION GET

    @GetMapping
    public List <ProductsResponse>findAll(){
        return service.findAll()
                .stream()
                .map(ProductsResponse::from)
                .toList();
    }

    //GET Y DEVOLVER UN 200 (EXISTE)
    @GetMapping("/{id}")
    public ProductsResponse findById(@PathVariable Long id){
        return ProductsResponse.from(service.findById(id));
    }

    //POST: VALIDAR LOS DATOS, REGISTRAR Y DEVOLVER 201 (CREADO)
    @PostMapping
    public ResposeEntity <ProductsResponse> create(@Valid @RequestBody ProductRequest request){
        ProductsResponse response = ProductsResponse.from(service.save(request))
                //DIVIDE PARA CREAR LA RUTA CON EL NUEVO ID GENERADO
        URI location = URI.create("api/v1/findAllProducts" + response.id())
                return ResponseEntity.created(location).body(response);

    }

    //PUT VALIDA Y ACTUALIZA EL PRODUCTO EXISTENTE
    @PutMapping
    public ProductsResponse update (@PathVariable Long id , @Valid @RequestBody ProductsRequest request){
        return ProductsResponse.from(service.update(id, request));
    }

    //DELETE REGRESA UN 204 SI ELIMINÓ EXITOSAMENTE Y 404 SI NO EXISTE
    @DeleteMapping("/{id}")
    public ResponseEntity<void> delete(@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }




}
