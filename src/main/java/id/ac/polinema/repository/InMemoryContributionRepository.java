package id.ac.polinema.repository;

import id.ac.polinema.model.ContributionItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Implementasi ContributionRepository di memori untuk pengujian unit dan demo cepat.
 *
 * @author jopan
 */
public class InMemoryContributionRepository implements ContributionRepository {

    private final List<ContributionItem> items = new ArrayList<>();

    @Override
    public void save(ContributionItem item) {
        Objects.requireNonNull(item, "ContributionItem must not be null");
        if (findById(item.getId()) != null) {
            throw new IllegalArgumentException("Contribution with id already exists: " + item.getId());
        }
        items.add(item);
    }

    @Override
    public void update(ContributionItem item) {
        Objects.requireNonNull(item, "ContributionItem must not be null");
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(item.getId())) {
                items.set(i, item);
                return;
            }
        }
        throw new IllegalArgumentException("Contribution not found for update: " + item.getId());
    }

    @Override
    public void deleteById(String id) {
        if (id == null || id.isBlank()) {
            return;
        }
        items.removeIf(item -> id.equals(item.getId()));
    }

    @Override
    public ContributionItem findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (ContributionItem item : items) {
            if (id.equals(item.getId())) {
                return item;
            }
        }
        return null;
    }

    @Override
    public List<ContributionItem> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }
}
