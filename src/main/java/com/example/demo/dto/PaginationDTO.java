package com.example.demo.dto;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

public class PaginationDTO {

    @Min(value = 1, message = "Page number must be at least 1")
    private int page = 1;

    @Min(value = 1, message = "Limit must be at least 1")
    @Max(value = 100, message = "Limit cannot exceed 100")
    private int limit = 10;

    // Constructors
    public PaginationDTO() {}

    public PaginationDTO(int page, int limit) {
        this.page = page;
        this.limit = limit;
    }

    // Getters & Setters
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getLimit() { return limit; }
    public void setLimit(int limit) { this.limit = limit; }
}
