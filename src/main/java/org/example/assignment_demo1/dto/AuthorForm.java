package org.example.assignment_demo1.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthorForm {

    private Long id;

    @NotBlank(message = "Author name is required")
    private String name;

    private String biography;
}
