package ro.mpp2025.Services;

import ro.mpp2025.Models.Tichet;

public interface IAgentiiObserver {
    void tichetCumparat(Tichet tichet) throws RuntimeException;
    void loggedOut() throws RuntimeException;
}
