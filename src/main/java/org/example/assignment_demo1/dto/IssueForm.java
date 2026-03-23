package org.example.assignment_demo1.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IssueForm {

    @NotNull(message = "Select a book")
    private Long bookId;

    @NotNull(message = "Select a borrower")
    private Long borrowerId;
}
