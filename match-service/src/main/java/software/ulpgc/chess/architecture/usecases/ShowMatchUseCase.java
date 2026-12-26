package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.MatchRepository;

import java.util.Optional;

public class ShowMatchUseCase implements UseCase<String, Optional<Match>> {
    private final MatchRepository repository;

    public ShowMatchUseCase(MatchRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Match> execute(String matchId) {
        return repository.find(matchId);
    }
}
