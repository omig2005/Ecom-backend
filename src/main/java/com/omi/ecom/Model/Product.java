package com.omi.ecom.Model;


import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
@ToString
public class Product {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long  productId;
   @Size(min=5,message = "ProductName  Should be Minimum of Size 10")
   private String productName;
   private String image;
    @Size(min=10,message = "Description Should be Minimum of Size 10")
   private String description;
   private Integer quantity;
   private double discount;
   private double price;
   private double specialPrice;

    @ManyToOne
    @JoinColumn(name ="category_id")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "seller_id")
    private User user;

//  👉Now think about carts:
//
//    Cart	CartItem	Product
//    Cart A	iPhone x 1	iPhone
//    Cart B	iPhone x 2	iPhone
//    Cart C	iPhone x 1	iPhone


   @OneToMany(mappedBy = "product",cascade = {CascadeType.PERSIST,CascadeType.MERGE,CascadeType.REMOVE},orphanRemoval = true,fetch = FetchType.EAGER)
    private List<CartItem> products=new ArrayList<>();




}
