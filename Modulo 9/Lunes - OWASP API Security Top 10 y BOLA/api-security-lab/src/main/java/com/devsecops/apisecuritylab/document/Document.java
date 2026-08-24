package com.devsecops.apisecuritylab.document;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "documents")
public class Document {
    @Id
    private Long id;
    private Long ownerId;
    private String name;
    private String type;
    private String content;

    protected Document() {
    }

    public Document(Long id, Long ownerId, String name, String type, String content) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
        this.type = type;
        this.content = content;
    }

    public Long getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getContent() { return content; }
}
