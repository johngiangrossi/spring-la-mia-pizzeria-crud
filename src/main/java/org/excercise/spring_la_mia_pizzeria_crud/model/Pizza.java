package org.excercise.spring_la_mia_pizzeria_crud.model;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


/*
    Una pizza avrà le seguenti informazioni :
    - un nome
    - una descrizione
    - una foto (url)
    - un prezzo
*/

@Entity
@Table(name = "pizzas")
public class Pizza {

    // fields

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String description;

    private String URL;

    private BigDecimal price;


    // getters
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
    
    public String getURL() {
        return URL;
    }

    public BigDecimal getPrice() {
        return price;
    }
    
    public Integer getId() {
        return id;
    }
    
    // setters
    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setURL(String uRL) {
        URL = uRL;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    
}
