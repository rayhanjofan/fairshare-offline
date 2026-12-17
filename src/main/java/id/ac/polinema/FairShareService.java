/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.polinema;

import id.ac.polinema.model.ContributionItem;
import id.ac.polinema.repository.ContributionRepository;
import java.util.List;
/**
 *
 * @author jopan
 */
public class FairShareService {
    private final ContributionRepository repository;

    public FairShareService(ContributionRepository repository) {
        this.repository = repository;
    }

    public void recordContribution(ContributionItem item) {
        repository.save(item);
    }

    public List<ContributionItem> getAllContributions() {
        return repository.findAll();
    }
}
