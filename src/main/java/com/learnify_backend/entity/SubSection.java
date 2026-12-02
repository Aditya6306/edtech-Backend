package com.learnify_backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "sub_sections")
public class SubSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String description;

    private String videoUrl;

    @JsonIgnore
    private String videoPublicId;

    @JsonIgnore
    private String videoFormat;

    private int duration;

    private int orderIndex;

    @Column(
        nullable = false,
        columnDefinition = "boolean default false"
    )
    private boolean freePreview = false;

    @ManyToOne
    @JoinColumn(
        name = "section_id",
        nullable = false
    )
    @JsonBackReference
    private Section section;
}