package com.example.smoke.service;

import jakarta.persistence.EntityManager;
import org.apache.commons.lang3.StringUtils;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LegacyService {

    private final EntityManager entityManager;

    public LegacyService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public void processItems(List<String> items) {
        List<String> processedItems = new ArrayList<>();
        for (String item : items) {
            if (StringUtils.isNotBlank(item)) {
                processedItems.add(item.toUpperCase());
            }
        }
        saveItems(processedItems);
    }

    private void saveItems(List<String> items) {
        for (String item : items) {
            entityManager.persist(new Item(item));
        }
    }

    public List<Item> getItems() {
        return entityManager.createQuery("SELECT i FROM Item i", Item.class).getResultList();
    }

    public static class Item {
        private String name;

        public Item(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}