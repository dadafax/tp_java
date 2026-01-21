package com.example.demo.controller;

import com.example.demo.model.Produit;
import com.example.demo.service.ProduitService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class ProduitController {

    private final ProduitService service;
    private final List<String> types = List.of("Vert","Noir","Oolong","Blanc","Pu-erh");
    private final List<String> origines = List.of("Chine","Japon","Inde","Sri Lanka","Taiwan");

    public ProduitController(ProduitService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String index(Model model,
                        @RequestParam(name = "search", required = false) String search,
                        @RequestParam(name = "type", required = false) String type,
                        @RequestParam(name = "sort", required = false) String sort,
                        @RequestParam(name = "dir", required = false, defaultValue = "asc") String dir) {

        List<Produit> produits = service.findAll();

        if (search != null && !search.isBlank()) {
            produits = produits.stream()
                    .filter(p -> p.getNom() != null && p.getNom().toLowerCase().contains(search.toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (type != null && !type.isBlank()) {
            produits = produits.stream()
                    .filter(p -> type.equals(p.getTypeThe()))
                    .collect(Collectors.toList());
        }

        if ("nom".equals(sort)) {
            produits.sort(Comparator.comparing(Produit::getNom, Comparator.nullsLast(String::compareToIgnoreCase)));
        } else if ("prix".equals(sort)) {
            produits.sort(Comparator.comparing(Produit::getPrix));
        } else if ("quantite".equals(sort)) {
            produits.sort(Comparator.comparing(Produit::getQuantiteStock));
        }

        if ("desc".equalsIgnoreCase(dir)) {
            Collections.reverse(produits);
        }

        model.addAttribute("produits", produits);
        model.addAttribute("types", types);
        model.addAttribute("origines", origines);
        model.addAttribute("search", search);
        model.addAttribute("selectedType", type);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "index";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("produit", new Produit());
        model.addAttribute("types", types);
        model.addAttribute("origines", origines);
        return "formulaire-produit";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("produit") Produit produit, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("types", types);
            model.addAttribute("origines", origines);
            return "formulaire-produit";
        }
        service.save(produit);
        return "redirect:/";
    }

    @GetMapping("/modifier/{id}")
    public String modifierForm(@PathVariable Long id, Model model) {
        Produit p = service.findById(id).orElseThrow(() -> new NoSuchElementException("Produit introuvable"));
        model.addAttribute("produit", p);
        model.addAttribute("types", types);
        model.addAttribute("origines", origines);
        return "formulaire-produit";
    }

    @PostMapping("/modifier/{id}")
    public String modifierSave(@PathVariable Long id, @Valid @ModelAttribute("produit") Produit produit,
                               BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("types", types);
            model.addAttribute("origines", origines);
            return "formulaire-produit";
        }
        produit.setId(id);
        service.save(produit);
        return "redirect:/";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id) {
        service.deleteById(id);
        return "redirect:/";
    }
}
