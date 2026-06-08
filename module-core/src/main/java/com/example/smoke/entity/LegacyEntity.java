package com.example.smoke.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

/**
 * Legacy JPA entity demonstrating patterns that need modernization:
 * - javax.persistence -> jakarta.persistence
 * - Explicit generic types -> diamond operator
 * - Hashtable -> ConcurrentHashMap or HashMap
 * - StringBuffer -> StringBuilder
 * - Field declarations should use explicit types (NOT var)
 */
@Entity
@Table(name = "legacy_entity")
@NamedQueries({
    @NamedQuery(name = "LegacyEntity.findAll", query = "SELECT e FROM LegacyEntity e"),
    @NamedQuery(name = "LegacyEntity.findByName", query = "SELECT e FROM LegacyEntity e WHERE e.name = :name")
})
public class LegacyEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description")
    private String description;

    // Legacy pattern: explicit generic type on instantiation - should use diamond operator
    @Transient
    private List<String> tags = new ArrayList<String>();

    // Legacy pattern: Hashtable field - should become ConcurrentHashMap (thread-safe context)
    @Transient
    private Hashtable<String, String> metadata = new Hashtable<String, String>();

    // Legacy pattern: explicit generic types - should use diamond operator
    @Transient
    private Map<String, List<String>> categoryMappings = new HashMap<String, List<String>>();

    public LegacyEntity() {
        // Default constructor for JPA
    }

    public LegacyEntity(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public void addTag(String tag) {
        this.tags.add(tag);
    }

    public Hashtable<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Hashtable<String, String> metadata) {
        this.metadata = metadata;
    }

    public void addMetadata(String key, String value) {
        this.metadata.put(key, value);
    }

    public Map<String, List<String>> getCategoryMappings() {
        return categoryMappings;
    }

    /**
     * Legacy pattern: StringBuffer usage - should use StringBuilder
     */
    public String buildSummary() {
        StringBuffer sb = new StringBuffer();
        sb.append("Entity[id=");
        sb.append(id);
        sb.append(", name=");
        sb.append(name);
        sb.append(", tags=");
        sb.append(tags.size());
        sb.append(", metadata=");
        sb.append(metadata.size());
        sb.append("]");
        return sb.toString();
    }

    /**
     * Method that builds a detailed report using StringBuffer
     */
    public String buildDetailedReport() {
        StringBuffer report = new StringBuffer();
        report.append("=== Entity Report ===\n");
        report.append("ID: ").append(id).append("\n");
        report.append("Name: ").append(name).append("\n");
        report.append("Description: ").append(description).append("\n");
        report.append("Tags: ");
        for (String tag : tags) {
            report.append(tag).append(", ");
        }
        report.append("\n");
        report.append("Metadata entries: ").append(metadata.size()).append("\n");
        return report.toString();
    }

    // Standard equals/hashCode/toString - demonstrate missing @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        LegacyEntity that = (LegacyEntity) obj;
        return id != null && id.equals(that.id);
    }

    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    public String toString() {
        return buildSummary();
    }
}
