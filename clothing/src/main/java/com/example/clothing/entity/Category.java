package com.example.clothing.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String categoryname;  // <-- Changed from 'name' to 'categoryname'

    @OneToMany(mappedBy = "category")
    private List<Product> products;
}
