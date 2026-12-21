package id.ac.polinema.repository;

import id.ac.polinema.model.ContributionItem;
import java.util.List;

/**
 * Kontrak repository CRUD lengkap untuk entitas ContributionItem.
 *
 * @author jopan
 */
public interface ContributionRepository {

    void save(ContributionItem item);

    void update(ContributionItem item);

    void deleteById(String id);

    ContributionItem findById(String id);

    List<ContributionItem> findAll();
}
