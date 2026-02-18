package io.h2o.GameParlour.service;


import io.h2o.GameParlour.model.GameSystem;
import io.h2o.GameParlour.repository.GameSystemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GameSystemService {

    @Autowired
    private GameSystemRepository gameSystemRepository;

    public GameSystem saveGameSystem(GameSystem gameSystem){
        return gameSystemRepository.save(gameSystem);
    }

    public GameSystem findById(Long id){
        return gameSystemRepository.findById(id).orElse(null);
    }
    public List<GameSystem> findAll() {
        return gameSystemRepository.findAll();
    }

//    public int updateGameSystem(Long id, boolean isAvailable) {
//        return gameSystemRepository.updateGameSystem(id, isAvailable, LocalDateTime.now());
//    }
}
