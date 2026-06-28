package com.example.demo.entity;

import jakarta.persistence.*;

import java.lang.annotation.Inherited;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.processing.Generated;

@Entity 
@Table(name="brands",schema="public")
public class Brand {
    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String name;

    public Brand(){}

    public Brand(String name){
        this.name=name;
    }

    public Long getId(){
        return id;
    }
    public void setId(Long id){
        this.id=id;
    }
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name=name;
    }
}
