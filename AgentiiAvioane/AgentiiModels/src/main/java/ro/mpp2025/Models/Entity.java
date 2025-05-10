package ro.mpp2025.Models;

public interface Entity<ID> {
    void setId(ID id);
    ID getId();
}
