package com.habittracker.backend.habit;

import com.habittracker.backend.exception.HabitNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HabitService {

    private final HabitRepository habitRepository;

    public HabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    public List<Habit> getAll() {
        return habitRepository.findAll();
    }

    public Habit getById(Long id) {
        return habitRepository.findById(id)
                .orElseThrow(() -> new HabitNotFoundException(id));
    }

    public Habit create(HabitRequest request) {
        Habit habit = new Habit(request.name(), request.description());
        return habitRepository.save(habit);
    }

    public Habit update(Long id, HabitRequest request) {
        Habit habit = getById(id);
        habit.setName(request.name());
        habit.setDescription(request.description());
        return habitRepository.save(habit);
    }

    public void delete(Long id) {
        if (!habitRepository.existsById(id)) {
            throw new HabitNotFoundException(id);
        }
        habitRepository.deleteById(id);
    }
}
