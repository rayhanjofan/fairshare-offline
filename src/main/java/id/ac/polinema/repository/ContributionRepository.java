/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.polinema.repository;

import id.ac.polinema.model.ContributionItem;
import java.util.List;

/**
 *
 * @author jopan
 */
public interface ContributionRepository {
    void save(ContributionItem item);
    List<ContributionItem> findAll();
}
