/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.polinema.repository;

import id.ac.polinema.model.ContributionItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author jopan
 */
public class InMemoryContributionRepository implements ContributionRepository {
    private final List<ContributionItem> items = new ArrayList<>();

    @Override
    public void save(ContributionItem item) {
        items.add(item);
    }

    @Override
    public List<ContributionItem> findAll() {
        return Collections.unmodifiableList(items);
    }
}
