package org.excercise.spring_la_mia_pizzeria_crud.controller;

import java.util.List;
import java.util.Optional;

import org.excercise.spring_la_mia_pizzeria_crud.model.Pizza;
import org.excercise.spring_la_mia_pizzeria_crud.repository.PizzaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;




/*
Indica che la classe è un controller Spring MVC.
Serve per gestire le richieste web e restituire risposte (come pagine HTML).
Spring rileva automaticamente questa classe e la registra come bean nel contesto dell'applicazione.
Registra la classe come gestore delle richieste web
*/
@Controller
/*
Mappa tutte le richieste che iniziano con /pizzas a questo controller.
Può essere usata sia a livello di classe (come in questo caso) che a livello di metodo.
A livello di classe, definisce un prefisso comune per tutte le rotte del controller.
*/
@RequestMapping("/pizzas")
public class PizzaController {

    /* 
    Serve per iniettare automaticamente un bean (cioè un componente gestito da Spring) all’interno di un’altra classe.
    Grazie al meccanismo di Dependency Injection, Spring si occupa di creare l’istanza e passarla dove serve.
    Evita di dover scrivere new manualmente: Spring gestisce tutto dietro le quinte.
    */
    @Autowired
    private PizzaRepository repository;


    // index
    /* 
    Mappa una richiesta HTTP GET a un metodo del controller.
    È una scorciatoia elegante per @RequestMapping(method = RequestMethod.GET).
    Usata per gestire richieste come visualizzare una lista, mostrare un dettaglio, ecc.
    */
    @GetMapping
    /*
    serve per gestire una richiesta HTTP GET e restituire una vista HTML
    Model model: oggetto fornito da Spring per passare dati alla vista.
        È un contenitore che permette di inserire attributi (dati) che saranno visibili nella pagina HTML.
        Funziona come una mappa chiave-valore: puoi aggiungere oggetti con model.addAttribute("nome", valore)
    @RequestParam è un'annotazione di Spring che serve per leggere i parametri dalla URL
        name = "keyword"	Nome del parametro da cercare nella URL o nel form
        required = false	Il parametro è facoltativo: se non c'è, non dà errore
        String keyword	Variabile che conterrà il valore del parametro
    */
    public String index(Model model, @RequestParam(name = "keyword", required = false) String keyword) {
        /* 
        uso repository per recuperare tutte le istanze di Pizza facendo query nel db, findAll() metodo della JpaRepository
        List<Pizza> result = repository.findAll();
        */


        /*
        Crea una variabile result che conterrà la lista di pizze da mostrare.
        All'inizio è null, ma verrà valorizzata subito dopo
            Se non è stato inserito alcun termine di ricerca (keyword è null o vuoto), allora:
            Recupera tutte le pizze dal database usando findAll()
            Se invece è stato inserito un keyword, allora:
            Cerca nel database tutte le pizze il cui nome contiene quella parola, ignorando maiuscole/minuscole
        */
        List<Pizza> result = null;
        if (keyword == null || keyword.isBlank()) {
            result = repository.findAll();
        } else {
            result = repository.findByNameContainingIgnoreCase(keyword);
        }


        /* 
        usata prima per testare con una lista vuota se il HTML funziona anche senza usare il db
        List<Pizza> result = new ArrayList<>(); 
        */


        // inserisce la lista dei pizze nel modello, accessibile nella view (HTML con Thymeleaf), list è come la lista sarà nominata nella pagina
        model.addAttribute("list", result);

        // specifica quale view deve essere reindirizzata alla fine, quale indirizzo HTML, deve corrispondere al indirizzo corretto 
        return "pizzas/index";
    }
    


    // show
    /*
    metodo del controller Spring Boot che gestisce la visualizzazione della pagina di dettaglio di una pizza
        Mappa una richiesta HTTP GET all’URL /show/{id} (es. /show/3)
        {id} è un parametro dinamico che rappresenta l’ID della pizza da mostrare
    Questo metodo serve per:
        Ricevere una richiesta come /pizzas/show/5
        Cercare la pizza con ID 5
        Mostrare i suoi dettagli se esiste
        Mostrare un messaggio di errore se non esiste
    */
    @GetMapping("/show/{id}")
    /*
    @PathVariable("id") dice a Spring di prendere il valore {id} dalla URL e assegnarlo alla variabile id
    Model model è l’oggetto che serve per passare dati alla vista HTML (Thymeleaf)
    */
    public String show(@PathVariable("id") Integer id, Model model) {

        /*
        Cerca nel database la pizza con quell’ID
        Il risultato è un Optional<Pizza>: può contenere una pizza oppure essere vuoto
        */
        Optional<Pizza> optionalPizza = repository.findById(id);

        /*
        Se la pizza esiste:
            La passa alla vista con model.addAttribute("pizza", ...)
            Imposta empty = false per dire che è stata trovata
        Se non esiste:
            Imposta empty = true per mostrare un messaggio di errore nella pagina
        */
        if (optionalPizza.isPresent()) {
            model.addAttribute("pizza", optionalPizza.get());
            model.addAttribute("empty", false);
        } else {
            model.addAttribute("empty", true);
        }

        // Dice a Spring di caricare il file show.html dentro la cartella templates/pizzas/
        return "pizzas/show";
    }
    
    
    // create
    /*
    serve per mostrare la pagina HTML dove si crea una nuova pizza
        Mappa una richiesta HTTP GET all’URL /create
        Quando l’utente visita /pizzas/create, questo metodo viene eseguito
    */
    @GetMapping("/create")
    /*
    È il metodo che gestisce la richiesta
    Riceve un oggetto Model per passare dati alla vista    
    */
    public String create(Model model) {

        /*
        Crea un nuovo oggetto Pizza vuoto
        Lo aggiunge al Model con il nome "pizza"
        Questo è fondamentale per far funzionare il form con th:object="${pizza}" e th:field="*{...}" in Thymeleaf
        */
        model.addAttribute("pizza", new Pizza());

        // Dice a Spring di caricare il file create.html dentro la cartella templates/pizzas/
        return "pizzas/create";
    }

    
    // create
    /*
    gestisce la creazione di una nuova pizza quando l’utente invia il form
        È il corrispettivo del POST per la rotta /create, e include validazione, controllo duplicati, salvataggio nel database e messaggio di conferma
    Mappa una richiesta HTTP POST all’URL /create
    Viene attivato quando l’utente invia il form di creazione
    */
    @PostMapping("/create")
    /*
    @ModelAttribute("pizza") → collega i dati del form all’oggetto Pizza
    @Valid → attiva la validazione automatica (es. @NotBlank, @DecimalMin, ecc.)
    BindingResult → contiene eventuali errori di validazione
    RedirectAttributes → permette di passare messaggi temporanei (flash) al redirect
    */
    public String save(@Valid @ModelAttribute("pizza") Pizza formPizza, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        
        /*
        Cerca nel database se esiste già una pizza con lo stesso nome
        Se sì, aggiunge un errore personalizzato al campo name
        Questo impedisce la creazione di duplicati
        */
        Optional<Pizza> optPizza = repository.findByName(formPizza.getName());
        if (optPizza.isPresent()) {
            bindingResult.addError(new ObjectError("name", "name already present"));
        }

        /*
        Se ci sono errori (di validazione o duplicati), torna alla pagina create.html
        Gli errori vengono mostrati nel form grazie a Thymeleaf (th:errors, th:errorClass
        */
        if (bindingResult.hasErrors()) {
            return "pizzas/create";
        }

        /*
        Salva la nuova pizza nel database
        Imposta un messaggio di successo da mostrare nella pagina /pizzas
        Esegue un redirect per evitare il reinvio del form (pattern Post/Redirect/Get)
        */
        repository.save(formPizza);
        redirectAttributes.addFlashAttribute("successMessage", "pizza created successfully");
        return "redirect:/pizzas";
    }
    
    
    // edit
    @GetMapping("/edit/{id}")
    /*
    @PathVariable("id") dice a Spring di prendere il valore {id} dalla URL e assegnarlo alla variabile id
    Model model è l’oggetto che serve per passare dati alla vista HTML (Thymeleaf)
    */
    public String edit(@PathVariable("id") Integer id, Model model) {

        /*
        Cerca la pizza nel database tramite il suo id
        findById(id) restituisce un Optional<Pizza>
        optPizza.get() prende il valore
        */
        Optional<Pizza> optPizza = repository.findById(id);
        Pizza pizza = optPizza.get();
        model.addAttribute("pizza", pizza);
        return "pizzas/edit";
    }
    
    
    // edit
    /*
    serve per gestire la modifica di una pizza esistente
    */
    @PostMapping("/edit/{id}")
    /*
    @PostMapping("/edit/{id}") → intercetta la richiesta POST all’URL /edit/{id} (es. /edit/3)
    @Valid → attiva la validazione automatica sulle annotazioni del modello Pizza (es. @NotBlank, @DecimalMin)
    @ModelAttribute("pizza") → collega i dati del form all’oggetto Pizza
    BindingResult → raccoglie eventuali errori di validazione
    Model → usato per passare dati alla vista, se necessario
    */
    public String update(@Valid @ModelAttribute("pizza") Pizza formPizza, BindingResult bindingResult, Model model,
            RedirectAttributes redirectAttributes) {

        // Recupera la pizza dal database usando l’ID ricevuto nel form
        Pizza oldPizza = repository.findById(formPizza.getId()).get();

        /*
        Confronta il nome originale con quello modificato
        Se è diverso, aggiunge un errore personalizzato: non è permesso cambiare il nome
        L’errore viene associato al campo "name" e sarà visibile nel form
        */
        if (!oldPizza.getName().equals(formPizza.getName())) {
            bindingResult.addError(new ObjectError("name", "Cannot change the Name!"));
        }
        
        /*
        Se ci sono errori (di validazione o personalizzati), torna alla pagina edit.html
        Gli errori saranno mostrati nel form grazie a Thymeleaf (th:errors, th:if
        */
        if (bindingResult.hasErrors()) {
            return "pizzas/edit";
        }     

        /*
        Salva la pizza modificata nel database
        Aggiungi un messaggio di successo con RedirectAttributes
        Esegue un redirect alla lista delle pizze (/pizzas) per evitare il reinvio del form
        */
        repository.save(formPizza);
        redirectAttributes.addFlashAttribute("successMessage", "Pizza updated successfully");
        return "redirect:/pizzas";
    }
    
    
    // delete
    /*
    serve per eliminare una pizza dal database in base al suo id
    Mappa una richiesta HTTP POST all’URL /delete/{id} (es. /delete/5)
    Viene attivato quando l’utente clicca su un bottone o invia un form per eliminare la pizza con id = 5
    */
    @PostMapping("/delete/{id}")
    /*
    Riceve l’id della pizza da eliminare come parametro
    @PathVariable("id") collega il valore dell’URL al parametro del metodo
    */
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        
        /*
        Chiama il metodo deleteById(...) del repository JPA
        Elimina la pizza con quell’id dal database
        messaggio di conferma della eliminazione
        */
        repository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Pizza eliminata con successo");
        
        /*
        Dopo l’eliminazione, fa un redirect alla lista delle pizze (/pizzas)
        Questo evita il reinvio del form e aggiorna la vista
        */
        return "redirect:/pizzas";
    }
    
    
}
