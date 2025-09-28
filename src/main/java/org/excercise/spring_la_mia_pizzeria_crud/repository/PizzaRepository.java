package org.excercise.spring_la_mia_pizzeria_crud.repository;

import java.util.List;
import java.util.Optional;

import org.excercise.spring_la_mia_pizzeria_crud.model.Pizza;
import org.springframework.data.jpa.repository.JpaRepository;

/*
Interfaccia repository per gestire l'entità Pizza nel database
JpaRepository è un'interfaccia di Spring Data JPA che fornisce metodi CRUD e query personalizzate
JpaRepository interfaccia di spring, che fa entrare nel contesto di spring come bean pizzaRepository
Pizza è la classe entità, Integer è il tipo della classe primaria della tabella
Grazie all'inversion of control, Spring crea automaticamente l'implementazione del repository
Possiamo usare i metodi generati da Spring quando ci servono, senza scrivere codice SQL
*/
public interface PizzaRepository extends JpaRepository<Pizza, Integer> {


    // Questo metodo cerca tutte le pizze il cui nome contiene la stringa passata, ignorando maiuscole/minuscole
    public List<Pizza> findByNameContainingIgnoreCase(String name);

    
    // Questo metodo cerca una pizza con nome esattamente uguale a quello passato. È case-sensitive per default
    public Optional <Pizza> findByName(String name);

    // @Query(value="select * from Pizza where id = ?1", nativeQuery=true)
    // public Pizza filtroNativo(Integer id);

    // @Query(value="select b from Pizza b where b.title = ?1")
    // public List<Pizza> filtroHQL(String title);
}
