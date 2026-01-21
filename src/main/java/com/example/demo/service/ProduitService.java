package com.example.demo.service;

import com.example.demo.model.Produit;
import com.example.demo.repository.ProduitRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProduitService {

    private final ProduitRepository repo;

    public ProduitService(ProduitRepository repo) {
        this.repo = repo;
    }

    public List<Produit> findAll() {
        return repo.findAll();
    }

    public Produit save(Produit p) {
        return repo.save(p);
    }

    public Optional<Produit> findById(Long id) {
        return repo.findById(id);
    }

    public void deleteById(Long id) {
        repo.deleteById(id);
    }

    public List<Produit> searchByName(String nom) {
        return repo.findByNomContainingIgnoreCase(nom);
    }

    public List<Produit> filterByType(String typeThe) {
        return repo.findByTypeThe(typeThe);
    }
}
